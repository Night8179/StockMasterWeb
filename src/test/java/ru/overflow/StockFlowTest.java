package ru.overflow;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.overflow.entity.*;
import ru.overflow.repository.*;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.data-locations=optional:classpath:/no-demo-data.sql")
@AutoConfigureMockMvc
@Transactional
class StockFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ProductRepository products;
    @Autowired SaleRepository sales;
    @Autowired jakarta.persistence.EntityManager em;
    User seller;
    Product product;
    static final String BASE = "/seller/products";

    @BeforeEach void setup() {
        seller = account("seller1", false);
        product = new Product();
        product.setName("Keyboard");
        product.setSeller(seller);
        product.setQuantity(100);
        product.setListPrice(new BigDecimal("3000"));
        products.saveAndFlush(product);
    }

    User account(String name, boolean admin) {
        User u = new User();
        u.setUsername(name);
        u.setFullName(name);
        u.setPassword("OnlyForTest1");
        u.setCompany("QA");
        u.setAdmin(admin);
        return users.save(u);
    }

    MockHttpSession login(User u) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").param("username", u.getUsername())
                .param("password", u.getPassword()))
            .andExpect(redirectedUrl(u.isAdmin() ? "/admin/dashboard" : "/profile"))
            .andExpect(request().sessionAttribute("currentUser", u))
            .andReturn().getRequest().getSession(false);
    }

    @Test void registerAndManageProduct() throws Exception {
        var form = post("/register").param("username","newSeller").param("company","QA")
            .param("fullName","New Seller").param("password","Test12345").param("confirmPassword","Test12345");
        mvc.perform(form).andExpect(redirectedUrl("/login?success"));
        mvc.perform(form).andExpect(model().attributeExists("errorMessage"));
        User user = users.findByUsername("newSeller").orElseThrow();
        assertThat(user.isAdmin()).isFalse();
        var session = login(user);
        mvc.perform(post(BASE).session(session).param("name","Mouse").param("quantity","20")
            .param("listPrice","1500")).andExpect(redirectedUrl(BASE));
        var item = products.findAll().stream().filter(p -> p.getName().equals("Mouse")).findFirst().orElseThrow();
        assertThat(item.getSeller().getId()).isEqualTo(user.getId());
        mvc.perform(post(BASE + "/{id}",item.getId()).session(session).param("name","Mouse Pro")
            .param("quantity","21").param("listPrice","1600")).andExpect(redirectedUrl(BASE));
        em.flush();
        em.clear();
        var updated = products.findById(item.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Mouse Pro");
        assertThat(updated.getQuantity()).isEqualTo(21);
        assertThat(updated.getListPrice()).isEqualByComparingTo("1600");
        mvc.perform(post(BASE + "/{id}/delete",item.getId()).session(session)).andExpect(redirectedUrl(BASE));
        assertThat(products.existsById(item.getId())).isFalse();
    }

    @Test void logoutAndLoginAgain() throws Exception {
        var session = login(seller);
        mvc.perform(get("/profile").session(session)).andExpect(status().isOk());
        mvc.perform(get("/logout").session(session)).andExpect(redirectedUrl("/login?logout"));
        assertThat(session.isInvalid()).isTrue();
        login(seller);
    }

    @ParameterizedTest
    @CsvSource({"seller1,wrongpass", "unknown,OnlyForTest1", "'',OnlyForTest1", "seller1,''", "'',''"})
    void invalidLogin(String name, String password) throws Exception {
        mvc.perform(post("/login").param("username", name).param("password", password))
            .andExpect(view().name("login"))
            .andExpect(request().sessionAttributeDoesNotExist("currentUser"))
            .andExpect(name.isEmpty() || password.isEmpty() ? model().hasErrors() : model().attributeExists("errorMessage"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin/dashboard","/admin/users","/admin/products","/admin/sales"})
    void adminOnly(String path) throws Exception {
        mvc.perform(get(path)).andExpect(redirectedUrl("/login?error=access_denied"));
        mvc.perform(get(path).session(login(seller))).andExpect(redirectedUrl("/login?error=access_denied"));
        mvc.perform(get(path).session(login(account("qaAdmin", true)))).andExpect(status().isOk());
    }

    @Test void adminDeleteIsProtected() throws Exception {
        String path = "/admin/products/" + product.getId() + "/delete";
        mvc.perform(post(path)).andExpect(redirectedUrl("/login?error=access_denied"));
        mvc.perform(post(path).session(login(seller))).andExpect(redirectedUrl("/login?error=access_denied"));
        checkStock(100, 0);
    }

    @Test void guestAndOtherSeller() throws Exception {
        mvc.perform(get(BASE)).andExpect(redirectedUrl("/login?error=auth_required"));
        var other = login(account("seller2", false));
        mvc.perform(get(BASE).session(other)).andExpect(model().attribute("products", java.util.List.of()));
        mvc.perform(get(BASE + "/{id}/edit", product.getId()).session(other))
            .andExpect(redirectedUrl(BASE + "?error=product_not_found"));
        mvc.perform(post(BASE + "/{id}/sell", product.getId()).session(other)
            .param("quantity","1").param("soldPrice","3000")).andExpect(model().attributeExists("errorMessage"));
        checkStock(100, 0);
    }

    void checkStock(int quantity, int count) {
        em.flush();
        em.clear();
        assertThat(products.findById(product.getId()).orElseThrow().getQuantity()).isEqualTo(quantity);
        assertThat(sales.count()).isEqualTo(count);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 100})
    void saleToDashboard(int n) throws Exception {
        var session = login(seller);
        String url = BASE + "/" + product.getId() + "/sell";
        mvc.perform(get(url).session(session)).andExpect(status().isOk());
        mvc.perform(post(url).session(session).param("quantity", "" + n).param("soldPrice", "3000"))
            .andExpect(redirectedUrl(BASE + "?success=sale_success"));
        for (int i = 0; i < 2; i++) mvc.perform(get(BASE).session(session)).andExpect(status().isOk());
        checkStock(100 - n, 1);
        Sale sale = sales.findAll().get(0);
        assertThat(sale.getSeller().getId()).isEqualTo(seller.getId());
        assertThat(sale.getProduct().getId()).isEqualTo(product.getId());
        assertThat(sale.getSoldAt()).isNotNull();
        assertThat(sale.getQuantity()).isEqualTo(n);
        var admin = login(account("qaAdmin", true));
        mvc.perform(get("/admin/sales").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/dashboard").session(admin))
            .andExpect(model().attribute("totalRevenue", BigDecimal.valueOf(3000L * n).setScale(2)));
    }

    @ParameterizedTest
    @CsvSource({"0,1,3000","10,15,3000","10,0,3000","10,-2,3000","10,1,0","10,1,-1"})
    void rejectedSale(int stock, String quantity, String price) throws Exception {
        product.setQuantity(stock);
        mvc.perform(post(BASE + "/{id}/sell",product.getId()).session(login(seller))
            .param("quantity",quantity).param("soldPrice",price))
            .andExpect(view().name("seller/sale-form"));
        checkStock(stock, 0);
    }
}

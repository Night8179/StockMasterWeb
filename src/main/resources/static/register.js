const password = document.getElementById('password');
const confirmPassword = document.getElementById('confirmPassword');
const registerForm = document.getElementById('registerForm');

// Проверка совпадения паролей (чтобы не гонять запрос на сервер зря)
function validatePasswords() {
    if (confirmPassword.value !== password.value) {
        confirmPassword.setCustomValidity('Пароли не совпадают');
    } else {
        confirmPassword.setCustomValidity('');
    }
}

password?.addEventListener('input', validatePasswords);
confirmPassword?.addEventListener('input', validatePasswords);

// При отправке проверяем HTML5-валидацию, но НЕ ОТМЕНЯЕМ отправку, если всё ок
registerForm?.addEventListener('submit', function (event) {
    validatePasswords();
    
    if (!registerForm.checkValidity()) {
        event.preventDefault(); // Блокируем отправку только если есть ошибки (пустые поля, короткий пароль)
        event.stopPropagation();
    }
    
    registerForm.classList.add('was-validated');
});
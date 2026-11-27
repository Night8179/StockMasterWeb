
const registerForm = document.getElementById('registerForm');

const password = document.getElementById('password');
const confirmPassword = document.getElementById('confirmPassword');

const errorMessage = document.getElementById('errorMessage');

// Проверка совпадения паролей
function validatePasswords() {
    if (confirmPassword.value !== password.value) {
        confirmPassword.setCustomValidity('Пароли не совпадают');
    } else {
        confirmPassword.setCustomValidity('');
    }
}


// Проверка при вводе пароля
password.addEventListener('input', () => {
    validatePasswords();
});

confirmPassword.addEventListener('input', () => {
    validatePasswords();
});

// Отправка формы
registerForm.addEventListener('submit', function(event) {

    event.preventDefault();

    validatePasswords();

    // Сброс предыдущих ошибок
    registerForm.classList.add('was-validated');

    // Проверка заполнения полей
    if (!registerForm.checkValidity()) {
        errorMessage.classList.remove('d-none');
        return;
    }

    // Все проверки пройдены
    errorMessage.classList.add('d-none');

    alert('Форма заполнена корректно!');

});

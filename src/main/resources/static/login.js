const loginForm = document.getElementById('loginForm');
const errorMessage = document.getElementById('errorMessage');

loginForm.addEventListener('submit', function (event) {

    event.preventDefault();

    // Включаем показ сообщений Bootstrap
    loginForm.classList.add('was-validated');

    // Проверка валидности полей
    if (!loginForm.checkValidity()) {
        errorMessage.classList.remove('d-none');
        return;
    }

    errorMessage.classList.add('d-none');

    // Заглушка вместо реального запроса (позже — fetch или Spring Security)
    const username = document.getElementById('username').value.trim();

    if (username.toLowerCase() === 'admin') {
        errorMessage.textContent = 'Неверный логин или пароль.';
        errorMessage.classList.remove('d-none');
        return;
    }

    alert('Вход выполнен успешно!');
});
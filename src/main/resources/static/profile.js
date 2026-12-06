document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('profileForm');
    const newPassword = document.getElementById('newPassword');
    const confirmNewPassword = document.getElementById('confirmNewPassword');
    const errorMsg = document.getElementById('clientErrorMsg');

    if (form) {
        form.addEventListener('submit', function (event) {
            
            // Скрываем прошлые ошибки
            errorMsg.classList.add('d-none');

            // Проверяем, начал ли пользователь вводить пароль
            if (newPassword.value.length > 0 || confirmNewPassword.value.length > 0) {
                
                // Проверка длины
                if (newPassword.value.length < 8) {
                    event.preventDefault(); // БЛОКИРУЕМ отправку
                    showError('Новый пароль должен содержать минимум 8 символов.');
                    return;
                }

                // Проверка совпадения
                if (newPassword.value !== confirmNewPassword.value) {
                    event.preventDefault(); // БЛОКИРУЕМ отправку
                    showError('Новые пароли не совпадают.');
                    return;
                }
            }
            
            // Если ошибок нет, форма уходит на сервер (redirect:/profile)
        });
    }

    function showError(message) {
        errorMsg.textContent = message;
        errorMsg.classList.remove('d-none');
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }
});
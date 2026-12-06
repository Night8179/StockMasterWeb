document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('profileForm');
    const newPassword = document.getElementById('newPassword');
    const confirmNewPassword = document.getElementById('confirmNewPassword');
    const errorMsg = document.getElementById('clientErrorMsg');
    const successMsg = document.getElementById('successMsg');

    if (form) {
        form.addEventListener('submit', function (event) {
            // Отменяем стандартную отправку формы (так как бэка нет)
            event.preventDefault(); 
            
            // Скрываем прошлые сообщения
            errorMsg.classList.add('d-none');
            successMsg.classList.add('d-none');

            // Проверяем, начал ли пользователь вводить пароль
            if (newPassword.value.length > 0 || confirmNewPassword.value.length > 0) {
                
                // Проверка длины
                if (newPassword.value.length < 8) {
                    showError('Новый пароль должен содержать минимум 8 символов.');
                    return;
                }

                // Проверка совпадения
                if (newPassword.value !== confirmNewPassword.value) {
                    showError('Новые пароли не совпадают.');
                    return;
                }
            }
            
            // Если всё ок — имитируем успешное сохранение
            successMsg.classList.remove('d-none');
            
            // Очищаем поля паролей
            newPassword.value = '';
            confirmNewPassword.value = '';
            
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }

    function showError(message) {
        errorMsg.textContent = message;
        errorMsg.classList.remove('d-none');
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }
});
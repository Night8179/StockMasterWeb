document.addEventListener('DOMContentLoaded', () => {
    // Ищем canvas для графика
    const chartElement = document.getElementById('salesChart');
    
    // Если элемент есть на странице, рисуем график
    if (chartElement) {
        const ctx = chartElement.getContext('2d');
        
        new Chart(ctx, {
            type: 'line',
            data: {
                labels: ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'],
                datasets: [{
                    label: 'Выручка (₽)',
                    data: [1200, 1900, 3000, 5000, 2000, 3000, 4500], // Позже заменим на реальные данные из БД
                    borderColor: '#17365D',
                    backgroundColor: 'rgba(23, 54, 93, 0.1)',
                    borderWidth: 2,
                    fill: true,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: '#e2e8f0' }
                    },
                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    }
});
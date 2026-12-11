document.addEventListener('DOMContentLoaded', () => {
    // Если данных нет или они пустые, графики просто отрисуются с нулями
    const dates = chartData.dates.map(d => {
        // Превращаем "2026-12-01" в "01.12" для красоты
        if (!d) return '';
        const parts = d.split('-');
        return `${parts[2]}.${parts[1]}`;
    });
    
    const revenue = chartData.revenueByDay;
    const productNames = chartData.productNames;
    const itemsSold = chartData.itemsSoldByProduct;
    const topNames = chartData.topProductNames;
    const topRevenue = chartData.topProductRevenue;

    // Цвета для графиков
    const brandColor = '#17365D';
    const bgColors = [
        'rgba(23, 54, 93, 0.8)', 
        'rgba(37, 99, 235, 0.8)', 
        'rgba(25, 135, 84, 0.8)', 
        'rgba(255, 193, 7, 0.8)', 
        'rgba(220, 53, 69, 0.8)'
    ];

    // 1. Линейный график (Выручка по дням)
    const revenueCtx = document.getElementById('revenueChart');
    if (revenueCtx) {
        new Chart(revenueCtx, {
            type: 'line',
            data: {
                labels: dates,
                datasets: [{
                    label: 'Выручка (₽)',
                    data: revenue,
                    borderColor: brandColor,
                    backgroundColor: 'rgba(23, 54, 93, 0.1)',
                    borderWidth: 2,
                    fill: true,
                    tension: 0.4,
                    pointBackgroundColor: brandColor
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, grid: { color: '#e2e8f0' } },
                    x: { grid: { display: false } }
                }
            }
        });
    }

    // 2. Круговая диаграмма (Доля продаж по товарам)
    const pieCtx = document.getElementById('pieChart');
    if (pieCtx) {
        new Chart(pieCtx, {
            type: 'doughnut',
            data: {
                labels: productNames,
                datasets: [{
                    data: itemsSold,
                    backgroundColor: bgColors,
                    borderWidth: 0
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'bottom', labels: { boxWidth: 12 } }
                },
                cutout: '65%'
            }
        });
    }

    // 3. Столбчатая диаграмма (Топ-5 по выручке)
    const barCtx = document.getElementById('barChart');
    if (barCtx) {
        new Chart(barCtx, {
            type: 'bar',
            data: {
                labels: topNames,
                datasets: [{
                    label: 'Выручка (₽)',
                    data: topRevenue,
                    backgroundColor: brandColor,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, grid: { color: '#e2e8f0' } },
                    x: { grid: { display: false } }
                }
            }
        });
    }
});
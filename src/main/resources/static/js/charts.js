document.addEventListener('DOMContentLoaded', function() {
    const donationsChartCanvas = document.getElementById('donationsChart');
    if (!donationsChartCanvas) return;

    // ✅ Chart.js dark theme defaults
    Chart.defaults.color = '#94a3b8';
    Chart.defaults.borderColor = 'rgba(255, 255, 255, 0.1)';
    Chart.defaults.font.family = "'Inter', 'Segoe UI', sans-serif";

    // ✅ 1. Daily Donations Line Chart (still uses sample data - needs backend date grouping)
    const ctxLine = donationsChartCanvas.getContext('2d');
    const gradientLine = ctxLine.createLinearGradient(0, 0, 0, 400);
    gradientLine.addColorStop(0, 'rgba(99, 102, 241, 0.5)');
    gradientLine.addColorStop(1, 'rgba(99, 102, 241, 0.0)');

    new Chart(ctxLine, {
        type: 'line',
        data: {
            labels: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
            datasets: [{
                label: 'Foods Donated',
                data: [12, 19, 15, 25, 22, 30, 28],
                borderColor: '#6366f1',
                backgroundColor: gradientLine,
                borderWidth: 3,
                pointBackgroundColor: '#6366f1',
                pointBorderColor: '#fff',
                fill: true,
                tension: 0.4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    backgroundColor: 'rgba(15, 23, 42, 0.9)',
                    titleColor: '#fff',
                    bodyColor: '#fff',
                    padding: 10,
                    cornerRadius: 8,
                    displayColors: false
                }
            },
            scales: {
                y: { beginAtZero: true, grid: { borderDash: [5, 5] } },
                x: { grid: { display: false } }
            }
        }
    });

    // ✅ 2. User Roles Pie Chart — REAL DATA
    const rolesChartCanvas = document.getElementById('rolesChart');
    if (rolesChartCanvas) {
        // get real counts from hidden inputs
        const donorCount = parseInt(document.getElementById('donorCount')?.value || 0);
        const ngoCount = parseInt(document.getElementById('ngoCount')?.value || 0);
        const volunteerCount = parseInt(document.getElementById('volunteerCount')?.value || 0);

        new Chart(rolesChartCanvas.getContext('2d'), {
            type: 'doughnut',
            data: {
                labels: ['Donors', 'NGOs', 'Volunteers'],
                datasets: [{
                    data: [donorCount, ngoCount, volunteerCount],
                    backgroundColor: [
                        '#6366f1',
                        '#22c55e',
                        '#fbbf24'
                    ],
                    borderWidth: 0,
                    hoverOffset: 4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '70%',
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { padding: 20, usePointStyle: true, pointStyle: 'circle' }
                    }
                }
            }
        });
    }

    // ✅ 3. Food Status Bar Chart — REAL DATA
    const statusChartCanvas = document.getElementById('statusChart');
    if (statusChartCanvas) {
        // get real counts from hidden inputs
        const availableCount = parseInt(document.getElementById('availableCount')?.value || 0);
        const claimedCount = parseInt(document.getElementById('claimedCount')?.value || 0);
        const deliveredCount = parseInt(document.getElementById('deliveredCount')?.value || 0);

        new Chart(statusChartCanvas.getContext('2d'), {
            type: 'bar',
            data: {
                labels: ['AVAILABLE', 'IN_PROGRESS', 'COMPLETED'],
                datasets: [{
                    label: 'Food Status',
                    data: [availableCount, claimedCount, deliveredCount],
                    backgroundColor: [
                        'rgba(99, 102, 241, 0.8)',
                        'rgba(251, 191, 36, 0.8)',
                        'rgba(34, 197, 94, 0.8)'
                    ],
                    borderRadius: 8,
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: { beginAtZero: true, grid: { borderDash: [5, 5] } },
                    x: { grid: { display: false } }
                }
            }
        });
    }
});
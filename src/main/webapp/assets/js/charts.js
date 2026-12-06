(function () {
    "use strict";

    let chartInstances = [];

    function getThemeColors() {
        const isDark = document.documentElement.getAttribute("data-theme") === "dark";
        return {
            textColor: isDark ? "#cbd5e1" : "#475569",
            gridColor: isDark ? "rgba(148, 163, 184, 0.14)" : "rgba(15, 23, 42, 0.07)"
        };
    }

    function destroyCharts() {
        chartInstances.forEach(function (c) {
            if (c) c.destroy();
        });
        chartInstances = [];
    }

    function renderCharts() {
        const payloadEl = document.getElementById("dashboardChartData");
        if (!payloadEl || typeof Chart === "undefined") return;

        let data;
        try {
            data = JSON.parse(payloadEl.textContent);
        } catch (e) {
            return;
        }

        destroyCharts();
        const theme = getThemeColors();

        const deptCtx = document.getElementById("deptEnrollmentChart");
        if (deptCtx) {
            chartInstances.push(new Chart(deptCtx, {
                type: "bar",
                data: {
                    labels: data.deptLabels,
                    datasets: [{
                        label: "Students",
                        data: data.deptCounts,
                        backgroundColor: ["#6366f1", "#3b82f6", "#0ea5e9", "#10b981", "#f59e0b", "#ec4899"],
                        borderRadius: 8,
                        maxBarThickness: 44
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } },
                    scales: {
                        x: { ticks: { color: theme.textColor }, grid: { display: false } },
                        y: {
                            beginAtZero: true,
                            ticks: { precision: 0, color: theme.textColor },
                            grid: { color: theme.gridColor }
                        }
                    }
                }
            }));
        }

        const attCtx = document.getElementById("attendanceBreakdownChart");
        if (attCtx) {
            chartInstances.push(new Chart(attCtx, {
                type: "doughnut",
                data: {
                    labels: data.attLabels,
                    datasets: [{
                        data: data.attCounts,
                        backgroundColor: ["#10b981", "#f59e0b", "#0ea5e9", "#ef4444"],
                        borderWidth: 0
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: "66%",
                    plugins: {
                        legend: {
                            position: "bottom",
                            labels: { color: theme.textColor, usePointStyle: true, padding: 14 }
                        }
                    }
                }
            }));
        }

        const avgMarksCtx = document.getElementById("avgMarksDeptChart");
        if (avgMarksCtx) {
            chartInstances.push(new Chart(avgMarksCtx, {
                type: "line",
                data: {
                    labels: data.avgMarksLabels,
                    datasets: [{
                        label: "Average Score (%)",
                        data: data.avgMarksValues,
                        borderColor: "#6366f1",
                        backgroundColor: "rgba(99, 102, 241, 0.16)",
                        fill: true,
                        tension: 0.35,
                        pointRadius: 4,
                        pointBackgroundColor: "#6366f1"
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } },
                    scales: {
                        x: { ticks: { color: theme.textColor }, grid: { display: false } },
                        y: {
                            beginAtZero: true,
                            max: 100,
                            ticks: { color: theme.textColor },
                            grid: { color: theme.gridColor }
                        }
                    }
                }
            }));
        }

        const gradeCtx = document.getElementById("gradeDistributionChart");
        if (gradeCtx) {
            chartInstances.push(new Chart(gradeCtx, {
                type: "bar",
                data: {
                    labels: data.gradeLabels,
                    datasets: [{
                        label: "Results",
                        data: data.gradeCounts,
                        backgroundColor: "#10b981",
                        borderRadius: 6,
                        maxBarThickness: 36
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } },
                    scales: {
                        x: { ticks: { color: theme.textColor }, grid: { display: false } },
                        y: {
                            beginAtZero: true,
                            ticks: { precision: 0, color: theme.textColor },
                            grid: { color: theme.gridColor }
                        }
                    }
                }
            }));
        }
    }

    document.addEventListener("DOMContentLoaded", renderCharts);
    window.addEventListener("edumanage:themeChanged", renderCharts);
})();

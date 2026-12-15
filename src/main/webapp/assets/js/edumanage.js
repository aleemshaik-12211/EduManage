(function () {
    "use strict";

    const THEME_KEY = "edumanage-theme";

    function applyTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        localStorage.setItem(THEME_KEY, theme);
        const icon = document.getElementById("themeToggleIcon");
        const label = document.getElementById("themeToggleLabel");
        if (icon) {
            icon.className = theme === "dark" ? "bi bi-sun-fill" : "bi bi-moon-stars-fill";
        }
        if (label) {
            label.textContent = theme === "dark" ? "Light" : "Dark";
        }
        window.dispatchEvent(new CustomEvent("edumanage:themeChanged", { detail: { theme } }));
    }

    function initTheme() {
        const saved = localStorage.getItem(THEME_KEY) || "light";
        applyTheme(saved);

        const toggleBtn = document.getElementById("themeToggleBtn");
        if (toggleBtn) {
            toggleBtn.addEventListener("click", function () {
                const current = document.documentElement.getAttribute("data-theme") || "light";
                applyTheme(current === "dark" ? "light" : "dark");
            });
        }
    }

    function initSidebarDrawer() {
        const sidebar = document.getElementById("eduSidebar");
        const backdrop = document.getElementById("sidebarBackdrop");
        const openBtn = document.getElementById("sidebarToggleBtn");

        if (!sidebar || !backdrop || !openBtn) return;

        function closeSidebar() {
            sidebar.classList.remove("show");
            backdrop.classList.remove("show");
        }

        openBtn.addEventListener("click", function () {
            sidebar.classList.toggle("show");
            backdrop.classList.toggle("show");
        });

        backdrop.addEventListener("click", closeSidebar);
    }

    function initToasts() {
        document.querySelectorAll(".toast").forEach(function (toastEl) {
            if (window.bootstrap && bootstrap.Toast) {
                const instance = new bootstrap.Toast(toastEl, { delay: 4500 });
                instance.show();
            }
        });
    }

    function initDeleteModal() {
        const modalEl = document.getElementById("confirmDeleteModal");
        if (!modalEl || !window.bootstrap) return;

        const messageEl = document.getElementById("deleteModalMessage");
        const idInput = document.getElementById("deleteModalId");
        const formEl = document.getElementById("deleteModalForm");

        document.addEventListener("click", function (event) {
            const btn = event.target.closest("[data-delete-trigger]");
            if (!btn) return;

            const actionUrl = btn.getAttribute("data-delete-url");
            const itemId = btn.getAttribute("data-delete-id");
            const itemName = btn.getAttribute("data-delete-name") || "this record";

            if (formEl && actionUrl) formEl.setAttribute("action", actionUrl);
            if (idInput) idInput.value = itemId || "";
            if (messageEl) {
                messageEl.textContent = "Are you sure you want to delete " + itemName + "? This action cannot be undone.";
            }

            const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
            modal.show();
        });
    }

    function initFormValidation() {
        document.querySelectorAll("form.needs-validation").forEach(function (form) {
            form.addEventListener("submit", function (event) {
                if (!form.checkValidity()) {
                    event.preventDefault();
                    event.stopPropagation();
                }
                form.classList.add("was-validated");
            }, false);
        });
    }

    function initLiveMarksCalculator() {
        const obtainedInput = document.getElementById("marksObtainedInput");
        const maxInput = document.getElementById("maxMarksInput");
        const previewEl = document.getElementById("liveGradePreview");
        if (!obtainedInput || !maxInput || !previewEl) return;

        function computeGrade(pct) {
            if (pct >= 90) return "A+";
            if (pct >= 80) return "A";
            if (pct >= 75) return "B+";
            if (pct >= 70) return "B";
            if (pct >= 65) return "C+";
            if (pct >= 60) return "C";
            if (pct >= 50) return "D";
            return "F";
        }

        function updatePreview() {
            const obtained = parseFloat(obtainedInput.value);
            const max = parseFloat(maxInput.value);
            if (!isNaN(obtained) && !isNaN(max) && max > 0 && obtained >= 0 && obtained <= max) {
                const pct = ((obtained / max) * 100).toFixed(2);
                const grade = computeGrade(parseFloat(pct));
                previewEl.textContent = pct + "% (" + grade + ")";
            } else {
                previewEl.textContent = "--";
            }
        }

        obtainedInput.addEventListener("input", updatePreview);
        maxInput.addEventListener("input", updatePreview);
        updatePreview();
    }

    function initHealthBadge() {
        const badge = document.getElementById("systemHealthBadge");
        const dot = document.getElementById("healthStatusDot");
        const text = document.getElementById("healthStatusText");
        if (!badge || !dot || !text) return;

        fetch(badge.getAttribute("href"))
            .then(function (resp) { return resp.json(); })
            .then(function (data) {
                if (data.status === "UP") {
                    dot.className = "rounded-circle bg-success";
                    text.textContent = "MySQL UP (" + data.latencyMs + "ms)";
                } else {
                    dot.className = "rounded-circle bg-danger";
                    text.textContent = "DB Offline";
                }
            })
            .catch(function () {
                dot.className = "rounded-circle bg-warning";
                text.textContent = "Health N/A";
            });
    }

    function initBulkAttendanceHelpers() {
        const selectAllCheckbox = document.getElementById("bulkSelectAll");
        const markAllPresentBtn = document.getElementById("markAllPresentBtn");
        if (selectAllCheckbox) {
            selectAllCheckbox.addEventListener("change", function () {
                document.querySelectorAll(".bulk-student-check").forEach(function (cb) {
                    cb.checked = selectAllCheckbox.checked;
                });
            });
        }
        if (markAllPresentBtn) {
            markAllPresentBtn.addEventListener("click", function () {
                document.querySelectorAll(".bulk-student-check").forEach(function (cb) {
                    cb.checked = true;
                });
                if (selectAllCheckbox) selectAllCheckbox.checked = true;
                document.querySelectorAll(".bulk-status-select").forEach(function (sel) {
                    sel.value = "PRESENT";
                });
            });
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        initTheme();
        initSidebarDrawer();
        initToasts();
        initDeleteModal();
        initFormValidation();
        initLiveMarksCalculator();
        initHealthBadge();
        initBulkAttendanceHelpers();
    });
})();

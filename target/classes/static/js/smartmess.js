document.addEventListener('DOMContentLoaded', () => {
    initToasts();
    initSidebarToggle();
    initStarRatings();
    initConfirmDialogs();
    initLoadingForms();
    initFormValidation();
});

function initToasts() {
    document.querySelectorAll('.sm-auto-toast').forEach(toastEl => {
        if (window.bootstrap && bootstrap.Toast) {
            const toast = new bootstrap.Toast(toastEl, { delay: 4500 });
            toast.show();
        }
    });
}

function initSidebarToggle() {
    const toggleBtn = document.getElementById('sidebarToggleBtn');
    const sidebar = document.getElementById('appSidebar');
    const backdrop = document.getElementById('sidebarBackdrop');
    if (!toggleBtn || !sidebar) return;

    const closeSidebar = () => {
        sidebar.classList.remove('open');
        if (backdrop) backdrop.classList.remove('show');
    };

    toggleBtn.addEventListener('click', () => {
        sidebar.classList.toggle('open');
        if (backdrop) backdrop.classList.toggle('show');
    });

    if (backdrop) {
        backdrop.addEventListener('click', closeSidebar);
    }
}

function initStarRatings() {
    document.querySelectorAll('[data-star-widget]').forEach(widget => {
        const inputId = widget.getAttribute('data-target-input');
        const input = document.getElementById(inputId);
        const stars = widget.querySelectorAll('.star-btn');
        if (!input || !stars.length) return;

        const paintStars = (val) => {
            stars.forEach(btn => {
                const v = parseInt(btn.getAttribute('data-value'), 10);
                const icon = btn.querySelector('i');
                if (v <= val) {
                    btn.classList.add('active');
                    if (icon) {
                        icon.classList.remove('bi-star');
                        icon.classList.add('bi-star-fill');
                    }
                } else {
                    btn.classList.remove('active');
                    if (icon) {
                        icon.classList.remove('bi-star-fill');
                        icon.classList.add('bi-star');
                    }
                }
            });
        };

        paintStars(parseInt(input.value || '5', 10));

        stars.forEach(btn => {
            btn.addEventListener('click', () => {
                const val = parseInt(btn.getAttribute('data-value'), 10);
                input.value = val;
                paintStars(val);
                updateOverallPreview();
            });
            btn.addEventListener('mouseenter', () => {
                paintStars(parseInt(btn.getAttribute('data-value'), 10));
            });
        });

        widget.addEventListener('mouseleave', () => {
            paintStars(parseInt(input.value || '5', 10));
        });
    });
}

function updateOverallPreview() {
    const ids = ['tasteRating', 'qualityRating', 'quantityRating', 'cleanlinessRating'];
    const values = ids.map(id => {
        const el = document.getElementById(id);
        return el ? parseInt(el.value || '5', 10) : null;
    }).filter(v => v !== null);

    if (values.length === 4) {
        const avg = (values.reduce((a, b) => a + b, 0) / 4).toFixed(1);
        const overallInput = document.getElementById('overallRating');
        const overallBadge = document.getElementById('overallRatingPreview');
        if (overallInput) overallInput.value = avg;
        if (overallBadge) overallBadge.textContent = avg + ' / 5.0';
    }
}

function initConfirmDialogs() {
    const modalEl = document.getElementById('confirmActionModal');
    if (!modalEl || !window.bootstrap) return;

    const modal = new bootstrap.Modal(modalEl);
    const msgEl = document.getElementById('confirmModalMessage');
    const titleEl = document.getElementById('confirmModalTitle');
    const confirmBtn = document.getElementById('confirmModalBtn');
    let pendingForm = null;

    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', e => {
            if (form.dataset.confirmed === 'true') return;
            e.preventDefault();
            pendingForm = form;
            if (titleEl) titleEl.textContent = form.getAttribute('data-confirm-title') || 'Confirm Action';
            if (msgEl) msgEl.textContent = form.getAttribute('data-confirm');
            modal.show();
        });
    });

    if (confirmBtn) {
        confirmBtn.addEventListener('click', () => {
            if (pendingForm) {
                pendingForm.dataset.confirmed = 'true';
                pendingForm.submit();
            }
        });
    }
}

function initLoadingForms() {
    document.querySelectorAll('form[data-loading]').forEach(form => {
        form.addEventListener('submit', () => {
            if (!form.checkValidity()) return;
            const btn = form.querySelector('button[type="submit"]');
            if (btn && !btn.disabled) {
                const label = btn.getAttribute('data-loading-text') || 'Saving...';
                btn.disabled = true;
                btn.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status"></span>${label}`;
            }
        });
    });
}

function initFormValidation() {
    document.querySelectorAll('.needs-validation').forEach(form => {
        form.addEventListener('submit', event => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
}

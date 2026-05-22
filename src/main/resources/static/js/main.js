// ===============================
// 🔥 EXPIRY TIMER (MAIN SYSTEM)
// ===============================
function initExpiryTimers() {

    document.querySelectorAll('.expiry-timer').forEach(el => {
        const expiryString = el.getAttribute('data-expiry-time');
        const textEl = el.querySelector('.countdown-text');

        if (!expiryString) {
            textEl.innerText = "No expiry";
            return;
        }

        const expiryTime = new Date(expiryString).getTime();

        if (isNaN(expiryTime)) {
            textEl.innerText = "No expiry";
            return;
        }

        let interval;

        function update() {
            const now = new Date().getTime();
            const distance = expiryTime - now;

            // ❌ Expired
            if (distance <= 0) {
                textEl.innerText = "Expired";
                el.classList.add('timer-danger');
                el.classList.remove('timer-warning', 'timer-safe');
                clearInterval(interval);
                return;
            }

            // ⏱ Time calc
            const hours = Math.floor(distance / (1000 * 60 * 60));
            const minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
            const seconds = Math.floor((distance % (1000 * 60)) / 1000);

            // 🎯 Smart display
            if (hours > 0) {
                textEl.innerText = `${hours}h ${minutes}m left`;
            } else if (minutes > 0) {
                textEl.innerText = `${minutes}m ${seconds}s left`;
            } else {
                textEl.innerText = `${seconds}s left`;
            }

            // 🎨 Color states
            if (hours < 2) {
                el.classList.add('timer-danger');
                el.classList.remove('timer-warning', 'timer-safe');
            } else if (hours < 5) {
                el.classList.add('timer-warning');
                el.classList.remove('timer-danger', 'timer-safe');
            } else {
                el.classList.add('timer-safe');
                el.classList.remove('timer-danger', 'timer-warning');
            }
        }

        update();
        interval = setInterval(update, 1000);
    });
}



// ─── Real Time Input Validation ───

function initValidation() {

    // ✅ Phone validation
    document.querySelectorAll('input[type=tel]').forEach(function(input) {
        input.addEventListener('input', function() {
            this.value = this.value.replace(/[^0-9]/g, '');
            if (this.value.length > 10) {
                this.value = this.value.slice(0, 10);
            }
            if (this.value.length === 10 && /^[6-9]/.test(this.value)) {
                this.classList.add('input-valid');
                this.classList.remove('input-invalid');
                showMessage(this, '✓ Valid mobile number', 'success');
            } else if (this.value.length > 0) {
                this.classList.add('input-invalid');
                this.classList.remove('input-valid');
                if (this.value.length < 10) {
                    showMessage(this, '✗ Must be 10 digits', 'error');
                } else {
                    showMessage(this, '✗ Must start with 6, 7, 8 or 9', 'error');
                }
            } else {
                this.classList.remove('input-valid', 'input-invalid');
                hideMessage(this);
            }
        });
    });

    // ✅ Email validation
    document.querySelectorAll('input[type=email]').forEach(function(input) {
        input.addEventListener('blur', function() {
            var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
            if (this.value.length === 0) return;
            if (emailRegex.test(this.value)) {
                this.classList.add('input-valid');
                this.classList.remove('input-invalid');
                showMessage(this, '✓ Valid email address', 'success');
            } else {
                this.classList.add('input-invalid');
                this.classList.remove('input-valid');
                showMessage(this, '✗ Invalid email format (e.g. name@gmail.com)', 'error');
            }
        });
        // clear on focus
        input.addEventListener('focus', function() {
            this.classList.remove('input-valid', 'input-invalid');
            hideMessage(this);
        });
    });

    // ✅ Password strength checker
    var passwordInput = document.getElementById('password');
    if (passwordInput) {
        passwordInput.addEventListener('input', function() {
            var password = this.value;
            var strength = checkPasswordStrength(password);
            updateStrengthBars(strength);
            updateStrengthText(strength, password);

            if (strength.score >= 4) {
                this.classList.add('input-valid');
                this.classList.remove('input-invalid');
            } else if (password.length > 0) {
                this.classList.add('input-invalid');
                this.classList.remove('input-valid');
            } else {
                this.classList.remove('input-valid', 'input-invalid');
            }
        });
    }

    // ✅ Name validation
    var nameInput = document.getElementById('name');
    if (nameInput) {
        nameInput.addEventListener('input', function() {
            this.value = this.value.replace(/[^a-zA-Z ]/g, '');
            if (this.value.length >= 3) {
                this.classList.add('input-valid');
                this.classList.remove('input-invalid');
                showMessage(this, '✓ Valid name', 'success');
            } else if (this.value.length > 0) {
                this.classList.add('input-invalid');
                this.classList.remove('input-valid');
                showMessage(this, '✗ Name must be at least 3 characters', 'error');
            }
        });
    }

    // ✅ Number inputs
    document.querySelectorAll('input[type=number]').forEach(function(input) {
        input.addEventListener('input', function() {
            if (parseInt(this.value) < 0) this.value = 0;
        });
    });
}

// ✅ Check password strength
function checkPasswordStrength(password) {
    var strength = { score: 0, checks: {} };
    strength.checks.length = password.length >= 8;
    strength.checks.uppercase = /[A-Z]/.test(password);
    strength.checks.number = /[0-9]/.test(password);
    strength.checks.special = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
    strength.score = Object.values(strength.checks).filter(Boolean).length;
    return strength;
}

// ✅ Update strength bars
function updateStrengthBars(strength) {
    var bars = ['bar1', 'bar2', 'bar3', 'bar4'];
    var colors = ['strength-weak', 'strength-medium', 'strength-medium', 'strength-strong'];

    bars.forEach(function(barId, index) {
        var bar = document.getElementById(barId);
        if (!bar) return;
        bar.className = 'strength-bar';
        if (index < strength.score) {
            bar.classList.add(colors[Math.min(strength.score - 1, 3)]);
        }
    });
}

// ✅ Update strength text
function updateStrengthText(strength, password) {
    var text = document.getElementById('strengthText');
    if (!text) return;

    if (password.length === 0) {
        text.textContent = '';
        return;
    }

    var missing = [];
    if (!strength.checks.length) missing.push('8+ characters');
    if (!strength.checks.uppercase) missing.push('uppercase letter');
    if (!strength.checks.number) missing.push('number');
    if (!strength.checks.special) missing.push('special character (!@#$%)');

    if (strength.score === 4) {
        text.textContent = '✓ Strong password';
        text.style.color = '#22c55e';
    } else if (strength.score === 3) {
        text.textContent = '⚠ Medium — add: ' + missing.join(', ');
        text.style.color = '#eab308';
    } else {
        text.textContent = '✗ Weak — missing: ' + missing.join(', ');
        text.style.color = '#ef4444';
    }
}

// ✅ Show validation message below input
function showMessage(input, message, type) {
    var msgEl = input.parentNode.querySelector('.validation-message');
    if (!msgEl) {
        msgEl = document.createElement('small');
        msgEl.className = 'validation-message';
        input.parentNode.appendChild(msgEl);
    }
    msgEl.textContent = message;
    msgEl.className = 'validation-message show ' + type;
}

// ✅ Hide validation message
function hideMessage(input) {
    var msgEl = input.parentNode.querySelector('.validation-message');
    if (msgEl) msgEl.className = 'validation-message';
}

document.addEventListener('DOMContentLoaded', function() {
    startCountdowns();
    initRatingModal();
    initValidation();

    var dateInput = document.querySelector('input[type=date]');
    if (dateInput) {
        dateInput.min = new Date().toISOString().split('T')[0];
    }
});
// ===============================
// ⚠️ OPTIONAL OLD COUNTDOWN SYSTEM
// (REMOVE if not used)
// ===============================
function startCountdowns() {
    document.querySelectorAll('.countdown-box').forEach(function(box) {
        var expiryStr = box.getAttribute('data-expiry');
        if (!expiryStr) return;

        var expiry = new Date(expiryStr);
        var timerEl = box.querySelector('.countdown-timer');

        function update() {
            var now = new Date();
            var remaining = Math.floor((expiry - now) / 1000);

            if (remaining <= 0) {
                timerEl.textContent = 'Expired';
                box.classList.add('countdown-urgent');
                return;
            }

            var h = Math.floor(remaining / 3600);
            var m = Math.floor((remaining % 3600) / 60);
            var s = remaining % 60;

            if (h > 0) {
                timerEl.textContent = h + 'h ' + m + 'm';
            } else {
                timerEl.textContent = m + 'm ' + String(s).padStart(2, '0') + 's';
            }

            if (remaining <= 3600) {
                box.classList.add('countdown-urgent');
            }
        }

        update();
        setInterval(update, 1000);
    });
}


// ===============================
// 🍱 FOOD TYPE SELECTOR
// ===============================
function selectType(type) {
    document.getElementById('foodTypeInput').value = type;

    document.getElementById('vegBtn').className = 'type-btn';
    document.getElementById('nonvegBtn').className = 'type-btn';

    if (type === 'VEG') {
        document.getElementById('vegBtn').classList.add('veg-selected');
    } else {
        document.getElementById('nonvegBtn').classList.add('nonveg-selected');
    }
}


// ===============================
// ⭐ RATING MODAL
// ===============================
function openRatingModal(foodId, btn) {
    var foodName = btn.getAttribute('data-foodname');

    document.getElementById('ratingFoodId').value = foodId;
    document.getElementById('ratingFoodName').textContent = foodName;
    document.getElementById('ratingModal').style.display = 'flex';

    // Reset stars
    document.querySelectorAll('.star').forEach(function(s) {
        s.textContent = '☆';
        s.style.color = 'var(--text-muted)';
    });

    document.getElementById('selectedRating').value = '';
}

function closeRatingModal() {
    document.getElementById('ratingModal').style.display = 'none';
}


// ===============================
// ⭐ INIT RATING EVENTS
// ===============================
function initRatingModal() {

    document.querySelectorAll('.star').forEach(function(star) {

        star.addEventListener('click', function() {
            var value = parseInt(this.getAttribute('data-value'));
            document.getElementById('selectedRating').value = value;

            document.querySelectorAll('.star').forEach(function(s, index) {
                s.textContent = index < value ? '★' : '☆';
                s.style.color = index < value ? '#fbbf24' : 'var(--text-muted)';
            });
        });

        star.addEventListener('mouseover', function() {
            var value = parseInt(this.getAttribute('data-value'));

            document.querySelectorAll('.star').forEach(function(s, index) {
                s.textContent = index < value ? '★' : '☆';
                s.style.color = index < value ? '#fbbf24' : 'var(--text-muted)';
            });
        });

        star.addEventListener('mouseleave', function() {
            var selected = document.getElementById('selectedRating').value;

            document.querySelectorAll('.star').forEach(function(s, index) {
                s.textContent = index < selected ? '★' : '☆';
                s.style.color = index < selected ? '#fbbf24' : 'var(--text-muted)';
            });
        });
    });

    // Close modal when clicking outside
    var modal = document.getElementById('ratingModal');
    if (modal) {
        modal.addEventListener('click', function(e) {
            if (e.target === this) closeRatingModal();
        });
    }
}


// ===============================
// 🚀 INIT EVERYTHING (ONLY ONE)
// ===============================
document.addEventListener("DOMContentLoaded", function () {

    initExpiryTimers();   // ✅ main timer
    startCountdowns();    // ⚠️ remove if unused
    initRatingModal();    // ⭐ modal

    // 📅 Min date restriction
    var dateInput = document.querySelector('input[type=date]');
    if (dateInput) {
        dateInput.min = new Date().toISOString().split('T')[0];
    }

});
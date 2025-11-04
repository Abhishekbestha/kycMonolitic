/**
 * Session Timeout Manager
 * Monitors user session and displays a modal before session expires
 * Provides options to refresh session or logout
 */

(function () {
    'use strict';

    // Configuration
    const CONFIG = {
        SESSION_TIMEOUT: 10 * 60 * 1000,      // 10 minutes in milliseconds (matches server.servlet.session.timeout)
        WARNING_TIME: 2 * 60 * 1000,          // Show warning 2 minutes before expiry
        CHECK_INTERVAL: 30 * 1000,            // Check every 30 seconds
        COUNTDOWN_INTERVAL: 1000              // Update countdown every second
    };

    // State
    let lastActivityTime = Date.now();
    let checkIntervalId = null;
    let countdownIntervalId = null;
    let isModalShown = false;

    /**
     * Initialize session timeout monitoring
     */
    function initSessionTimeout() {
        // Only initialize if modal exists in DOM
        if (!document.getElementById('sessionTimeoutModal')) {
            console.warn('Session timeout modal not found in DOM. Skipping initialization.');
            return;
        }

        resetActivity();
        attachActivityListeners();
        startMonitoring();
    }

    /**
     * Reset activity timestamp
     */
    function resetActivity() {
        lastActivityTime = Date.now();
    }

    /**
     * Attach event listeners for user activity
     */
    function attachActivityListeners() {
        const activityEvents = ['mousedown', 'keydown', 'scroll', 'touchstart', 'click'];

        activityEvents.forEach(function (event) {
            document.addEventListener(event, function () {
                if (!isModalShown) {
                    resetActivity();
                }
            }, true);
        });

        // Track AJAX activity
        if (window.jQuery) {
            $(document).ajaxComplete(function () {
                if (!isModalShown) {
                    resetActivity();
                }
            });
        }
    }

    /**
     * Start monitoring session timeout
     */
    function startMonitoring() {
        checkIntervalId = setInterval(checkSessionTimeout, CONFIG.CHECK_INTERVAL);
    }

    /**
     * Stop monitoring session timeout
     */
    function stopMonitoring() {
        if (checkIntervalId) {
            clearInterval(checkIntervalId);
            checkIntervalId = null;
        }
        if (countdownIntervalId) {
            clearInterval(countdownIntervalId);
            countdownIntervalId = null;
        }
    }

    /**
     * Check if session is about to expire
     */
    function checkSessionTimeout() {
        const currentTime = Date.now();
        const inactiveTime = currentTime - lastActivityTime;
        const timeUntilExpiry = CONFIG.SESSION_TIMEOUT - inactiveTime;

        // Show warning modal if approaching timeout
        if (timeUntilExpiry <= CONFIG.WARNING_TIME && !isModalShown) {
            showTimeoutModal(timeUntilExpiry);
        }

        // Auto-logout if session expired
        if (timeUntilExpiry <= 0) {
            handleSessionExpiry();
        }
    }

    /**
     * Show timeout warning modal
     */
    function showTimeoutModal(remainingTime) {
        isModalShown = true;

        const modal = new bootstrap.Modal(document.getElementById('sessionTimeoutModal'), {
            backdrop: 'static',
            keyboard: false
        });

        modal.show();
        startCountdown(remainingTime);
    }

    /**
     * Hide timeout modal
     */
    function hideTimeoutModal() {
        const modalElement = document.getElementById('sessionTimeoutModal');
        const modal = bootstrap.Modal.getInstance(modalElement);
        if (modal) {
            modal.hide();
        }
        isModalShown = false;

        if (countdownIntervalId) {
            clearInterval(countdownIntervalId);
            countdownIntervalId = null;
        }
    }

    /**
     * Start countdown timer in modal
     */
    function startCountdown(initialTime) {
        let remainingTime = initialTime;

        updateCountdownDisplay(remainingTime);

        countdownIntervalId = setInterval(function () {
            remainingTime -= CONFIG.COUNTDOWN_INTERVAL;

            if (remainingTime <= 0) {
                clearInterval(countdownIntervalId);
                handleSessionExpiry();
            } else {
                updateCountdownDisplay(remainingTime);
            }
        }, CONFIG.COUNTDOWN_INTERVAL);
    }

    /**
     * Update countdown display in modal
     */
    function updateCountdownDisplay(milliseconds) {
        const seconds = Math.ceil(milliseconds / 1000);
        const minutes = Math.floor(seconds / 60);
        const remainingSeconds = seconds % 60;

        const displayText = minutes + ':' + (remainingSeconds < 10 ? '0' : '') + remainingSeconds;

        const countdownElement = document.getElementById('sessionCountdown');
        if (countdownElement) {
            countdownElement.textContent = displayText;
        }
    }

    /**
     * Handle continue button click - refresh session
     */
    function handleContinueSession() {
        // Show loading state
        const continueBtn = document.getElementById('continueSessionBtn');
        if (continueBtn) {
            continueBtn.disabled = true;
            continueBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Refreshing...';
        }

        // Make AJAX call to refresh session
        $.ajax({
            url: 'web/refreshSession',
            type: 'POST',
            headers: {
                "Authorization": $('#txn').val()
            },
            data: {
                txn: $('#txn').val()
            },
            success: function (response) {
                if (response && response.status) {
                    // Session refreshed successfully
                    resetActivity();
                    hideTimeoutModal();

                    // Reset button state
                    if (continueBtn) {
                        continueBtn.disabled = false;
                        continueBtn.innerHTML = 'Continue';
                    }

                    // Show success message
                    if (typeof toastrmessg === 'function') {
                        toastrmessg('success', 'Session refreshed successfully');
                    }
                } else {
                    // Session refresh failed
                    handleSessionExpiry();
                }
            },
            error: function (xhr, status, error) {
                console.error('Session refresh failed:', error);
                handleSessionExpiry();
            }
        });
    }

    /**
     * Handle logout button click or session expiry
     */
    function handleSessionExpiry() {
        stopMonitoring();

        // Clear all session data
        if (window.sessionStorage) {
            sessionStorage.clear();
        }
        if (window.localStorage) {
            // Only clear session-related items, preserve persistent settings if any
            localStorage.removeItem('txn');
            localStorage.removeItem('sessionData');
        }

        // Clear any form data
        if (window.name) {
            window.name = '';
        }

        // Make AJAX call to invalidate session on server
        $.ajax({
            url: 'web/logoutSession',
            type: 'POST',
            headers: {
                "Authorization": $('#txn').val()
            },
            data: {
                txn: $('#txn').val()
            },
            async: false,
            complete: function () {
                // Redirect to contact admin page
                window.location.href = 'contact-admin-page';
            }
        });
    }

    /**
     * Attach event handlers to modal buttons
     */
    function attachModalHandlers() {
        const continueBtn = document.getElementById('continueSessionBtn');
        const logoutBtn = document.getElementById('logoutSessionBtn');

        if (continueBtn) {
            continueBtn.addEventListener('click', handleContinueSession);
        }

        if (logoutBtn) {
            logoutBtn.addEventListener('click', handleSessionExpiry);
        }
    }

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            attachModalHandlers();
            initSessionTimeout();
        });
    } else {
        attachModalHandlers();
        initSessionTimeout();
    }

    // Expose public API
    window.SessionTimeout = {
        init: initSessionTimeout,
        reset: resetActivity,
        stop: stopMonitoring
    };

})();

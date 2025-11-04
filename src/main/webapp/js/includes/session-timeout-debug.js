/**
 * Session Timeout Debug Helper
 *
 * DEVELOPMENT ONLY - DO NOT DEPLOY TO PRODUCTION
 *
 * This file provides debugging utilities for testing the session timeout feature.
 * Load this script in development to get access to debugging commands.
 *
 * Usage:
 *   Include this script after session-timeout.js in your JSP:
 *   <script src="${pageContext.request.contextPath}/js/includes/session-timeout-debug.js"></script>
 *
 *   Or load dynamically in browser console:
 *   $.getScript('js/includes/session-timeout-debug.js');
 */

(function() {
    'use strict';

    // Store monitor interval ID
    let monitorIntervalId = null;
    let countdownTestInterval = null;

    // Create global debug object
    window.SessionTimeoutDebug = {

        /**
         * Display current session timeout status
         */
        status: function() {
            console.log('%c=== Session Timeout Status ===', 'color: #4CAF50; font-weight: bold; font-size: 14px;');
            console.log('');

            // Check initialization
            console.log('%cInitialization:', 'font-weight: bold;');
            console.log('  SessionTimeout Object:', typeof SessionTimeout !== 'undefined' ? '✅ Loaded' : '❌ Not Loaded');
            console.log('  Modal in DOM:', $('#sessionTimeoutModal').length > 0 ? '✅ Present' : '❌ Missing');
            console.log('  CSS Loaded:', $('link[href*="session-timeout.css"]').length > 0 ? '✅ Yes' : '❌ No');
            console.log('');

            // Check page state
            console.log('%cPage State:', 'font-weight: bold;');
            console.log('  Current Page:', window.location.pathname);
            console.log('  Transaction Token:', $('#txn').length > 0 ? ($('#txn').val() ? '✅ Present' : '⚠️ Empty') : '❌ Missing');
            console.log('  Common.js Loaded:', typeof initializeSessionTimeout !== 'undefined' ? '✅ Yes' : '❌ No');
            console.log('');

            // Check modal state
            console.log('%cModal State:', 'font-weight: bold;');
            const modalElement = document.getElementById('sessionTimeoutModal');
            if (modalElement) {
                const isVisible = $('#sessionTimeoutModal').hasClass('show');
                console.log('  Modal Visible:', isVisible ? '✅ Yes' : '❌ No');
                console.log('  Countdown Text:', $('#sessionCountdown').text() || 'N/A');
                console.log('  Continue Button:', $('#continueSessionBtn').length > 0 ? '✅ Present' : '❌ Missing');
                console.log('  Logout Button:', $('#logoutSessionBtn').length > 0 ? '✅ Present' : '❌ Missing');
            } else {
                console.log('  Modal Element: ❌ Not in DOM');
            }
            console.log('');

            // Check configuration
            console.log('%cConfiguration:', 'font-weight: bold;');
            console.log('  Session Timeout: 10 minutes (600000ms)');
            console.log('  Warning Time: 2 minutes before expiry (120000ms)');
            console.log('  Check Interval: Every 30 seconds (30000ms)');
            console.log('');

            console.log('%c============================', 'color: #4CAF50; font-weight: bold;');
        },

        /**
         * Force show the timeout modal
         */
        showModal: function() {
            const modalElement = document.getElementById('sessionTimeoutModal');
            if (!modalElement) {
                console.error('❌ Modal not found in DOM. Has session timeout initialized?');
                return;
            }

            const modal = new bootstrap.Modal(modalElement, {
                backdrop: 'static',
                keyboard: false
            });
            modal.show();

            console.log('✅ Modal shown manually');
            console.log('   Use SessionTimeoutDebug.hideModal() to close it');
        },

        /**
         * Force hide the timeout modal
         */
        hideModal: function() {
            const modalElement = document.getElementById('sessionTimeoutModal');
            if (!modalElement) {
                console.error('❌ Modal not found in DOM');
                return;
            }

            const modal = bootstrap.Modal.getInstance(modalElement);
            if (modal) {
                modal.hide();
                console.log('✅ Modal hidden');
            } else {
                console.warn('⚠️ Modal instance not found. It may not be showing.');
            }
        },

        /**
         * Test countdown with custom duration
         * @param {number} seconds - Duration in seconds (default: 30)
         */
        testCountdown: function(seconds = 30) {
            // Clear any existing countdown test
            if (countdownTestInterval) {
                clearInterval(countdownTestInterval);
            }

            // Show modal first
            this.showModal();

            let remaining = seconds;
            console.log(`🔄 Starting ${seconds} second countdown test...`);
            console.log('   Watch the countdown in the modal and console');
            console.log('');

            countdownTestInterval = setInterval(() => {
                const mins = Math.floor(remaining / 60);
                const secs = remaining % 60;
                const displayTime = mins + ':' + (secs < 10 ? '0' : '') + secs;

                $('#sessionCountdown').text(displayTime);

                // Log every 5 seconds
                if (remaining % 5 === 0 || remaining <= 10) {
                    console.log(`   ⏱️  ${displayTime}`);
                }

                remaining--;

                if (remaining < 0) {
                    clearInterval(countdownTestInterval);
                    countdownTestInterval = null;
                    console.log('');
                    console.log('✅ Countdown test complete!');
                    console.log('   Use SessionTimeoutDebug.hideModal() to close the modal');
                }
            }, 1000);
        },

        /**
         * Stop any running countdown test
         */
        stopCountdown: function() {
            if (countdownTestInterval) {
                clearInterval(countdownTestInterval);
                countdownTestInterval = null;
                console.log('✅ Countdown test stopped');
            } else {
                console.log('⚠️ No countdown test is running');
            }
        },

        /**
         * Start real-time monitoring of session timeout state
         * Updates every 2 seconds
         */
        monitor: function() {
            if (monitorIntervalId) {
                console.warn('⚠️ Monitoring is already running. Use stopMonitor() to stop it first.');
                return;
            }

            console.log('🔍 Starting real-time monitoring...');
            console.log('   Console will update every 2 seconds');
            console.log('   Use SessionTimeoutDebug.stopMonitor() to stop');
            console.log('');

            monitorIntervalId = setInterval(() => {
                console.clear();
                this.status();
            }, 2000);
        },

        /**
         * Stop real-time monitoring
         */
        stopMonitor: function() {
            if (monitorIntervalId) {
                clearInterval(monitorIntervalId);
                monitorIntervalId = null;
                console.log('✅ Real-time monitoring stopped');
            } else {
                console.log('⚠️ Monitoring is not running');
            }
        },

        /**
         * Test the refresh session endpoint
         */
        testRefresh: function() {
            console.log('🔄 Testing session refresh endpoint...');

            if (!$('#txn').val()) {
                console.error('❌ No transaction token found');
                return;
            }

            $.ajax({
                url: 'web/refreshSession',
                type: 'POST',
                headers: {
                    "Authorization": $('#txn').val()
                },
                data: {
                    txn: $('#txn').val()
                },
                success: function(response) {
                    console.log('✅ Refresh Session Response:');
                    console.log(response);
                    if (response.status) {
                        console.log('%c✅ Session refreshed successfully!', 'color: green; font-weight: bold;');
                    } else {
                        console.log('%c❌ Session refresh failed: ' + response.message, 'color: red; font-weight: bold;');
                    }
                },
                error: function(xhr, status, error) {
                    console.error('❌ Error calling refresh endpoint:');
                    console.error('   Status:', xhr.status);
                    console.error('   Error:', error);
                    console.error('   Response:', xhr.responseText);
                }
            });
        },

        /**
         * Test the logout endpoint (WARNING: This will log you out!)
         */
        testLogout: function() {
            console.warn('⚠️ WARNING: This will actually log you out!');
            console.log('   Use testLogoutDryRun() for a safe test');
            console.log('');

            const proceed = confirm('This will log you out. Continue?');
            if (!proceed) {
                console.log('❌ Logout test cancelled');
                return;
            }

            console.log('🔄 Testing logout endpoint...');

            $.ajax({
                url: 'web/logoutSession',
                type: 'POST',
                headers: {
                    "Authorization": $('#txn').val()
                },
                data: {
                    txn: $('#txn').val()
                },
                success: function(response) {
                    console.log('✅ Logout Response:');
                    console.log(response);
                    console.log('Redirecting to contact-admin-page in 2 seconds...');
                    setTimeout(() => {
                        window.location.href = 'contact-admin-page';
                    }, 2000);
                },
                error: function(xhr, status, error) {
                    console.error('❌ Error calling logout endpoint:');
                    console.error('   Status:', xhr.status);
                    console.error('   Error:', error);
                }
            });
        },

        /**
         * Dry run test of logout endpoint (checks without logging out)
         */
        testLogoutDryRun: function() {
            console.log('🔍 Testing logout endpoint (dry run - will not actually logout)');
            console.log('   Checking if endpoint is accessible...');

            // Just check the endpoint exists without actually logging out
            $.ajax({
                url: 'web/logoutSession',
                type: 'OPTIONS', // Use OPTIONS to check without executing
                success: function() {
                    console.log('✅ Logout endpoint is accessible');
                },
                error: function(xhr) {
                    if (xhr.status === 200 || xhr.status === 405) {
                        console.log('✅ Logout endpoint is accessible (received status: ' + xhr.status + ')');
                    } else {
                        console.error('❌ Logout endpoint may not be accessible');
                        console.error('   Status:', xhr.status);
                    }
                }
            });
        },

        /**
         * Simulate user activity to reset the timer
         */
        simulateActivity: function() {
            console.log('🖱️ Simulating user activity...');

            // Trigger various activity events
            $(document).trigger('mousedown');
            $(document).trigger('keydown');
            $(document).trigger('scroll');

            console.log('✅ Activity events triggered');
            console.log('   Session timeout timer should be reset');
        },

        /**
         * Get quick start commands
         */
        help: function() {
            console.log('%c╔════════════════════════════════════════════════════════════╗', 'color: #2196F3;');
            console.log('%c║      Session Timeout Debug Helper - Command Reference      ║', 'color: #2196F3; font-weight: bold;');
            console.log('%c╚════════════════════════════════════════════════════════════╝', 'color: #2196F3;');
            console.log('');
            console.log('%cBasic Commands:', 'color: #4CAF50; font-weight: bold;');
            console.log('  SessionTimeoutDebug.status()');
            console.log('    → Show current status of session timeout feature');
            console.log('');
            console.log('  SessionTimeoutDebug.help()');
            console.log('    → Show this help message');
            console.log('');

            console.log('%cModal Testing:', 'color: #FF9800; font-weight: bold;');
            console.log('  SessionTimeoutDebug.showModal()');
            console.log('    → Manually show the timeout modal');
            console.log('');
            console.log('  SessionTimeoutDebug.hideModal()');
            console.log('    → Manually hide the timeout modal');
            console.log('');
            console.log('  SessionTimeoutDebug.testCountdown(30)');
            console.log('    → Test countdown with 30 seconds (or any number)');
            console.log('');
            console.log('  SessionTimeoutDebug.stopCountdown()');
            console.log('    → Stop any running countdown test');
            console.log('');

            console.log('%cReal-time Monitoring:', 'color: #9C27B0; font-weight: bold;');
            console.log('  SessionTimeoutDebug.monitor()');
            console.log('    → Start real-time monitoring (updates every 2 seconds)');
            console.log('');
            console.log('  SessionTimeoutDebug.stopMonitor()');
            console.log('    → Stop real-time monitoring');
            console.log('');

            console.log('%cEndpoint Testing:', 'color: #F44336; font-weight: bold;');
            console.log('  SessionTimeoutDebug.testRefresh()');
            console.log('    → Test the session refresh endpoint');
            console.log('');
            console.log('  SessionTimeoutDebug.testLogoutDryRun()');
            console.log('    → Check if logout endpoint is accessible (safe)');
            console.log('');
            console.log('  SessionTimeoutDebug.testLogout()');
            console.log('    → Test logout endpoint (WARNING: Actually logs you out!)');
            console.log('');

            console.log('%cUtilities:', 'color: #00BCD4; font-weight: bold;');
            console.log('  SessionTimeoutDebug.simulateActivity()');
            console.log('    → Simulate user activity to reset timer');
            console.log('');

            console.log('%cQuick Examples:', 'color: #607D8B; font-weight: bold;');
            console.log('  // Check current status');
            console.log('  SessionTimeoutDebug.status();');
            console.log('');
            console.log('  // Test modal with 15 second countdown');
            console.log('  SessionTimeoutDebug.testCountdown(15);');
            console.log('');
            console.log('  // Start monitoring in real-time');
            console.log('  SessionTimeoutDebug.monitor();');
            console.log('');
            console.log('  // Test session refresh');
            console.log('  SessionTimeoutDebug.testRefresh();');
            console.log('');
        },

        /**
         * Get version info
         */
        version: function() {
            console.log('Session Timeout Debug Helper v1.0.0');
            console.log('LankaPay KYC Application');
            console.log('For development use only');
        }
    };

    // Auto-run on load
    console.log('%c╔════════════════════════════════════════════════════════════╗', 'color: #2196F3; font-size: 12px;');
    console.log('%c║   Session Timeout Debug Helper Loaded Successfully! ✅    ║', 'color: #2196F3; font-weight: bold; font-size: 12px;');
    console.log('%c╚════════════════════════════════════════════════════════════╝', 'color: #2196F3; font-size: 12px;');
    console.log('');
    console.log('%cType SessionTimeoutDebug.help() for available commands', 'color: #4CAF50; font-style: italic;');
    console.log('');

})();

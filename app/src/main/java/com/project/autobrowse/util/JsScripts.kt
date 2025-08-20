package com.project.autobrowse.util

object JsScripts {
    // Google Search Automation - Only runs on main Google page, not search results
    val googleSearch = """
        (function() {
            try {
                // Only run if we're on the main Google search page (not results page)
                if (window.location.href.includes('search?')) {
                    console.log('Already on search results page, skipping automation');
                    return;
                }
                
                // Try multiple selectors for Google search
                var searchBox = document.querySelector('textarea[name="q"]') || 
                               document.querySelector('input[name="q"]') ||
                               document.querySelector('textarea[title*="Search"]') ||
                               document.querySelector('input[title*="Search"]');
                
                if (searchBox && !searchBox.value) { // Only fill if empty
                    searchBox.value = 'Android';
                    searchBox.focus();
                    
                    // Add a small delay before submitting
                    setTimeout(function() {
                        // Try to submit the form
                        var form = searchBox.closest('form');
                        if (form) {
                            form.submit();
                        } else {
                            // Alternative: trigger Enter key
                            var event = new KeyboardEvent('keydown', {
                                key: 'Enter',
                                code: 'Enter',
                                which: 13,
                                keyCode: 13,
                                bubbles: true
                            });
                            searchBox.dispatchEvent(event);
                        }
                        console.log('Google search automated successfully');
                    }, 500);
                } else if (searchBox && searchBox.value) {
                    console.log('Search box already has value, skipping automation');
                } else {
                    console.log('Google search box not found');
                }
            } catch (e) {
                console.error('Error in Google search automation:', e);
            }
        })();
    """.trimIndent()

    // GeeksforGeeks login automation - More robust
    val gfgLogin = """
        (function() {
            try {
                // Wait a bit for dynamic content to load
                setTimeout(function() {
                    var emailInput = document.querySelector('input[placeholder*="Username"]') ||
                                   document.querySelector('input[placeholder*="Email"]') ||
                                   document.querySelector('input[type="email"]') ||
                                   document.querySelector('input[name*="email"]') ||
                                   document.querySelector('input[name*="username"]');
                    
                    var passwordInput = document.querySelector('input[placeholder*="password"]') ||
                                       document.querySelector('input[type="password"]');
                    
                    if (emailInput && passwordInput) {
                        emailInput.value = 'princekumar.112107@gmail.com';
                        passwordInput.value = 'My@1Coding$';
                        
                        // Focus on inputs to trigger any validation
                        emailInput.focus();
                        emailInput.blur();
                        passwordInput.focus();
                        passwordInput.blur();
                        
                        console.log('GeeksforGeeks login fields filled');
                        
                        // Uncomment to auto-submit (be careful!)
                        // var submitBtn = document.querySelector('button[type="submit"]') ||
                        //                document.querySelector('input[type="submit"]') ||
                        //                document.querySelector('button:contains("Login")');
                        // if (submitBtn) submitBtn.click();
                    } else {
                        console.log('Login fields not found on GeeksforGeeks');
                    }
                }, 1000);
            } catch (e) {
                console.error('Error in GeeksforGeeks automation:', e);
            }
        })();
    """.trimIndent()

    // W3Schools Form Automation - More robust
    val w3schoolsForm = """
        (function() {
            try {
                var firstNameInput = document.querySelector('input[name="firstname"]') ||
                                   document.querySelector('input[placeholder*="First"]');
                var lastNameInput = document.querySelector('input[name="lastname"]') ||
                                  document.querySelector('input[placeholder*="Last"]');
                
                if (firstNameInput) {
                    firstNameInput.value = 'Prince';
                    firstNameInput.focus();
                    firstNameInput.blur();
                }
                
                if (lastNameInput) {
                    lastNameInput.value = 'Kumar';
                    lastNameInput.focus();
                    lastNameInput.blur();
                }
                
                if (firstNameInput || lastNameInput) {
                    console.log('W3Schools form fields filled');
                    
                    // Uncomment to auto-submit
                    // setTimeout(function() {
                    //     var submitBtn = document.querySelector('input[type="submit"]') ||
                    //                    document.querySelector('button[type="submit"]');
                    //     if (submitBtn) submitBtn.click();
                    // }, 500);
                } else {
                    console.log('Form fields not found on W3Schools');
                }
            } catch (e) {
                console.error('Error in W3Schools automation:', e);
            }
        })();
    """.trimIndent()

    // Additional script for data extraction example
    val extractPageInfo = """
        (function() {
            try {
                var pageInfo = {
                    title: document.title,
                    url: window.location.href,
                    links: Array.from(document.querySelectorAll('a')).length,
                    images: Array.from(document.querySelectorAll('img')).length,
                    forms: Array.from(document.querySelectorAll('form')).length
                };
                console.log('Page Info:', JSON.stringify(pageInfo, null, 2));
                return JSON.stringify(pageInfo);
            } catch (e) {
                console.error('Error extracting page info:', e);
                return '{}';
            }
        })();
    """.trimIndent()
}
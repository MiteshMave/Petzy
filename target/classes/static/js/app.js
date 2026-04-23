var API = window.location.origin;

function saveSession(email, role) {
    localStorage.setItem('email', email);
    localStorage.setItem('role', role);
}

function getEmail() {
    return localStorage.getItem('email');
}

function getRole() {
    return localStorage.getItem('role');
}

function logout() {
    localStorage.clear();
    window.location.href = '/login.html';
}

function requireLogin() {
    var email = localStorage.getItem('email');
    if (!email) {
        window.location.href = '/login.html';
        return null;
    }
    return email;
}

function showAlert(id, message, type) {
    var el = document.getElementById(id);
    if (!el) return;
    el.textContent = message;
    el.className = 'alert ' + type + ' show';
    setTimeout(function() {
        el.classList.remove('show');
    }, 4000);
}

function apiCall(url, method, body) {
    method = method || 'GET';
    body   = body   || null;

    var options = {
        method:  method,
        headers: { 'Content-Type': 'application/json' }
    };

    if (body) {
        options.body = JSON.stringify(body);
    }

    return fetch(API + url, options)
        .then(function(response) {
            return response.text();
        })
        .then(function(text) {
            try {
                return JSON.parse(text);
            } catch(e) {
                return text;
            }
        })
        .catch(function(error) {
            console.error('API call failed:', error);
            return null;
        });
        function deleteCall(url) {
            return fetch(API + url, {
                method: 'DELETE',
                headers: { 'Content-Type': 'application/json' }
            }).then(function(r) { return r.text(); })
              .catch(function(e) { console.error(e); });
        }
}
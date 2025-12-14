let currentUser = null;
let authToken = null;
let isLoginMode = true;
let editingSweetId = null;

// Initialize app
document.addEventListener('DOMContentLoaded', function() {
    checkAuthStatus();
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('auth-form').addEventListener('submit', handleAuth);
    document.getElementById('add-sweet-form').addEventListener('submit', handleSweetForm);
}

function checkAuthStatus() {
    authToken = localStorage.getItem('authToken');
    const userEmail = localStorage.getItem('userEmail');
    const userRole = localStorage.getItem('userRole');
    
    if (authToken && userEmail) {
        currentUser = { email: userEmail, role: userRole };
        showApp();
    } else {
        showAuth();
    }
}

function showAuth() {
    document.getElementById('auth-section').classList.remove('hidden');
    document.getElementById('app-section').classList.add('hidden');
    document.getElementById('user-info').classList.add('hidden');
    document.getElementById('hero-section').classList.remove('hidden');
}

async function showApp() {
    document.getElementById('auth-section').classList.add('hidden');
    document.getElementById('app-section').classList.remove('hidden');
    document.getElementById('user-info').classList.remove('hidden');
    document.getElementById('hero-section').classList.add('hidden');
    document.getElementById('user-email').textContent = currentUser.email;
    
    // Show admin controls if user role is ADMIN
    if (currentUser.role === 'ADMIN') {
        document.getElementById('admin-controls').classList.remove('hidden');
    } else {
        document.getElementById('admin-controls').classList.add('hidden');
    }
    
    loadSweets();
    showToast('Welcome back! 🍭', 'success');
}



function toggleAuth() {
    isLoginMode = !isLoginMode;
    const title = document.getElementById('auth-title');
    const btn = document.getElementById('auth-btn');
    const btnText = btn.querySelector('.btn-text');
    const switchText = document.getElementById('auth-switch-text');
    const switchLink = document.querySelector('.switch-link');
    const adminOption = document.getElementById('admin-option');
    
    if (isLoginMode) {
        title.textContent = 'Welcome Back';
        btnText.textContent = 'Sign In';
        switchText.textContent = "Don't have an account?";
        switchLink.textContent = 'Create Account';
        adminOption.style.display = 'none';
    } else {
        title.textContent = 'Create Account';
        btnText.textContent = 'Sign Up';
        switchText.textContent = 'Already have an account?';
        switchLink.textContent = 'Sign In';
        adminOption.style.display = 'block';
    }
}

async function handleAuth(e) {
    e.preventDefault();
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const isAdmin = document.getElementById('register-as-admin')?.checked;
    
    let endpoint = '/api/auth/login';
    if (!isLoginMode) {
        endpoint = isAdmin ? '/api/auth/register-admin' : '/api/auth/register';
    }
    
    try {
        showLoading();
        const response = await fetch(endpoint, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });
        
        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            currentUser = { email: data.email, role: data.role };
            
            localStorage.setItem('authToken', authToken);
            localStorage.setItem('userEmail', data.email);
            localStorage.setItem('userRole', data.role);
            
            setTimeout(() => {
                hideLoading();
                showApp();
            }, 1000);
        } else {
            hideLoading();
            const errorData = await response.text();
            showToast('Authentication failed: ' + errorData, 'error');
        }
    } catch (error) {
        hideLoading();
        showToast('Error: ' + error.message, 'error');
    }
}

function logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userRole');
    authToken = null;
    currentUser = null;
    showAuth();
    showToast('Logged out successfully!', 'success');
}

async function loadSweets() {
    try {
        const response = await fetch('/api/sweets', {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (response.ok) {
            const sweets = await response.json();
            displaySweets(sweets);
        } else {
            showToast('Failed to load sweets', 'error');
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

async function searchSweets() {
    const query = document.getElementById('search-input').value;
    if (!query) {
        loadSweets();
        return;
    }
    
    try {
        const response = await fetch(`/api/sweets/search?name=${encodeURIComponent(query)}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (response.ok) {
            const sweets = await response.json();
            displaySweets(sweets);
        } else {
            showToast('Search failed', 'error');
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

function displaySweets(sweets) {
    const container = document.getElementById('sweets-list');
    const emptyState = document.getElementById('empty-state');
    
    container.innerHTML = '';
    
    if (sweets.length === 0) {
        emptyState.classList.remove('hidden');
        return;
    }
    
    emptyState.classList.add('hidden');
    
    sweets.forEach((sweet, index) => {
        const sweetCard = document.createElement('div');
        sweetCard.className = `sweet-card ${sweet.quantity === 0 ? 'out-of-stock' : ''}`;
        sweetCard.style.opacity = '0';
        sweetCard.style.transform = 'translateY(20px)';
        sweetCard.style.transition = 'all 0.3s ease';
        
        sweetCard.innerHTML = `
            <div class="sweet-info">
                <h3>${sweet.name}</h3>
                <div class="sweet-meta">
                    <div class="meta-item">
                        <i class="fas fa-tag"></i>
                        <span>${sweet.category}</span>
                    </div>
                    <div class="meta-item">
                        <i class="fas fa-boxes"></i>
                        <span>${sweet.quantity} in stock</span>
                    </div>
                </div>
                <div class="sweet-price">₹${sweet.price}</div>
                <div class="sweet-actions">
                    <button class="btn purchase-btn" onclick="purchaseSweet(${sweet.id})" 
                            ${sweet.quantity === 0 ? 'disabled' : ''}>
                        <i class="fas fa-shopping-cart"></i>
                        ${sweet.quantity === 0 ? 'Out of Stock' : 'Purchase'}
                    </button>
                    ${currentUser && currentUser.role === 'ADMIN' ? `
                        <button class="btn edit-btn" onclick="editSweet(${sweet.id})">
                            <i class="fas fa-edit"></i> Edit
                        </button>
                        <button class="btn delete-btn" onclick="deleteSweet(${sweet.id})">
                            <i class="fas fa-trash"></i> Delete
                        </button>
                        <button class="btn restock-btn" onclick="restockSweet(${sweet.id})">
                            <i class="fas fa-plus"></i> Restock
                        </button>
                    ` : ''}
                </div>
            </div>
        `;
        
        container.appendChild(sweetCard);
        
        // Add entrance animation
        setTimeout(() => {
            sweetCard.style.opacity = '1';
            sweetCard.style.transform = 'translateY(0)';
        }, index * 100);
    });
}

function showAddForm() {
    editingSweetId = null;
    document.getElementById('form-title').innerHTML = '<i class="fas fa-candy-cane"></i> Add New Sweet';
    document.getElementById('sweet-form').classList.remove('hidden');
    document.getElementById('add-sweet-form').reset();
}

function hideForm() {
    document.getElementById('sweet-form').classList.add('hidden');
    editingSweetId = null;
}

async function handleSweetForm(e) {
    e.preventDefault();
    
    const sweetData = {
        name: document.getElementById('sweet-name').value,
        category: document.getElementById('sweet-category').value,
        price: parseFloat(document.getElementById('sweet-price').value),
        quantity: parseInt(document.getElementById('sweet-quantity').value)
    };
    
    const url = editingSweetId ? `/api/sweets/${editingSweetId}` : '/api/sweets';
    const method = editingSweetId ? 'PUT' : 'POST';
    
    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify(sweetData)
        });
        
        if (response.ok) {
            hideForm();
            loadSweets();
            showToast('Sweet saved successfully! 🍭', 'success');
        } else if (response.status === 403) {
            hideForm();
            showToast('Access denied! Only admin users can manage sweets.', 'error');

        } else {
            const errorText = await response.text();
            showToast('Failed to save sweet: ' + errorText, 'error');
            console.error('Error:', response.status, errorText);
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

async function purchaseSweet(id) {
    try {
        const response = await fetch(`/api/sweets/${id}/purchase`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (response.ok) {
            loadSweets();
            showToast('Purchase successful! Enjoy your sweet! 🎉', 'success');
        } else {
            showToast('Purchase failed. Please try again.', 'error');
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

async function editSweet(id) {
    try {
        const response = await fetch('/api/sweets', {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (response.ok) {
            const sweets = await response.json();
            const sweet = sweets.find(s => s.id === id);
            
            if (sweet) {
                editingSweetId = id;
                document.getElementById('form-title').innerHTML = '<i class="fas fa-edit"></i> Edit Sweet';
                document.getElementById('sweet-name').value = sweet.name;
                document.getElementById('sweet-category').value = sweet.category;
                document.getElementById('sweet-price').value = sweet.price;
                document.getElementById('sweet-quantity').value = sweet.quantity;
                document.getElementById('sweet-form').classList.remove('hidden');
            }
        }
    } catch (error) {
        showToast('Error: ' + error.message, 'error');
    }
}

async function deleteSweet(id) {
    if (confirm('Are you sure you want to delete this sweet?')) {
        try {
            const response = await fetch(`/api/sweets/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${authToken}` }
            });
            
            if (response.ok) {
                loadSweets();
                showToast('Sweet deleted successfully!', 'success');
            } else if (response.status === 403) {
                showToast('Access denied! Only admin users can delete sweets.', 'error');
            } else {
                showToast('Delete failed. Please try again.', 'error');
            }
        } catch (error) {
            showToast('Error: ' + error.message, 'error');
        }
    }
}

async function restockSweet(id) {
    const quantity = prompt('Enter quantity to add:');
    if (quantity && parseInt(quantity) > 0) {
        try {
            const response = await fetch(`/api/sweets/${id}/restock?quantity=${quantity}`, {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${authToken}` }
            });
            
            if (response.ok) {
                loadSweets();
                showToast(`Successfully restocked with ${quantity} items! 📦`, 'success');
            } else if (response.status === 403) {
                showToast('Access denied! Only admin users can restock sweets.', 'error');
            } else {
                showToast('Restock failed. Please try again.', 'error');
            }
        } catch (error) {
            showToast('Error: ' + error.message, 'error');
        }
    }
}

// Utility Functions
function showLoading() {
    document.getElementById('loading').classList.remove('hidden');
}

function hideLoading() {
    document.getElementById('loading').classList.add('hidden');
}

function showToast(message, type = 'success') {
    const toastContainer = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    
    const icon = type === 'success' ? 'fas fa-check-circle' : 'fas fa-exclamation-circle';
    const color = type === 'success' ? '#96ceb4' : '#ff9ff3';
    
    toast.innerHTML = `
        <i class="${icon}" style="color: ${color}"></i>
        <span>${message}</span>
    `;
    
    toastContainer.appendChild(toast);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%)';
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 300);
    }, 3000);
}
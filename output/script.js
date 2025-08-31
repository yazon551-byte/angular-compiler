// Generated from TypeScript file
// Angular-like State Management System
class StateManager {
    constructor() {
        this.state = new Map();
        this.listeners = new Set();
    }

    setState(key, value) {
        const oldValue = this.state.get(key);
        this.state.set(key, value);
        this.notifyListeners(key, oldValue, value);
    }

    getState(key) {
        return this.state.get(key);
    }

    addListener(listener) {
        this.listeners.add(listener);
    }

    removeListener(listener) {
        this.listeners.delete(listener);
    }

    notifyListeners(key, oldValue, newValue) {
        this.listeners.forEach(listener => {
            listener(key, oldValue, newValue);
        });
    }
}

// Global state manager instance
const stateManager = new StateManager();

// Angular-like Navigation System
class NavigationManager {
    constructor() {
        this.routes = new Map();
        this.currentRoute = 'products';
        this.listeners = new Set();
        this.initializeRoutes();
    }

    initializeRoutes() {
        this.routes.set('products', 'products-list');
        this.routes.set('add-product', 'add-product-form');
        this.routes.set('product-details', 'product-details');
    }

    navigateTo(route) {
        const oldRoute = this.currentRoute;
        this.currentRoute = route;
        this.notifyListeners(oldRoute, route);
        this.updateView();
    }

    updateView() {
        // Hide all views
        const views = ['products-list', 'add-product-form', 'product-details'];
        views.forEach(viewId => {
            const element = document.getElementById(viewId);
            if (element) {
                element.style.display = 'none';
            }
        });

        // Show current view
        const currentViewId = this.routes.get(this.currentRoute);
        if (currentViewId) {
            const element = document.getElementById(currentViewId);
            if (element) {
                element.style.display = 'block';
            }
        }
    }

    addListener(listener) {
        this.listeners.add(listener);
    }

    notifyListeners(oldRoute, newRoute) {
        this.listeners.forEach(listener => {
            listener(oldRoute, newRoute);
        });
    }
}

// Global navigation manager instance
const navigationManager = new NavigationManager();

// Product Management System
const COMPILATION_TIMESTAMP = '1756615834865';
let products = [{"image":"https://cdn.arstechnica.net/wp-content/uploads/2023/11/IMG_1415.jpeg","price":2499.0,"name":"MacBook M3 Pro","description":"Latest Apple Silicon - Model 2024","id":1.0},{"image":"https://i.pcmag.com/imagery/reviews/00FoSmoRUFmf56h19nzQfcw-4.jpg","price":1899.0,"name":"Lenovo Legion 7","description":"Gaming Beast - Model 2025","id":2.0},{"image":"https://www.notebookcheck.net/fileadmin/Notebooks/Asus/ROG_Strix_G16_G614JZ/Asus_ROG_Strix_13.jpg","price":1699.0,"name":"ASUS ROG Strix G16","description":"Ultimate Gaming Experience - Model 2024","id":3.0},{"image":"https://www.techadvisor.com/wp-content/uploads/2022/06/dell_xps_15__2020__review.jpg?quality=50&strip=all","price":2199.0,"name":"Dell XPS 15","description":"Professional Workstation - Model 2024","id":4.0}];
let currentProduct = null;

// Enhanced State Management
const appState = {
    products: products,
    currentView: 'products',
    currentProduct: null,
    isLoading: false,
    editingProductId: null
};

// Navigation functions
function showAddProduct() {
    navigationManager.navigateTo('add-product');
    appState.currentView = 'add';
    // Reset edit mode when switching to add mode
    appState.editingProductId = null;
    // Reset button text
    const submitBtn = document.querySelector('#product-form button[type="submit"]');
    if (submitBtn) submitBtn.textContent = '➕ Add Product';
    // Clear form
    const form = document.getElementById('product-form');
    if (form) form.reset();
}

function showProducts() {
    navigationManager.navigateTo('products');
    appState.currentView = 'products';
    // Ensure products are rendered after navigation
    setTimeout(() => renderProducts(), 10);
}

function showProductDetails(product) {
    navigationManager.navigateTo('product-details');
    appState.currentProduct = product;
    appState.currentView = 'details';
    renderProductDetails(product);
}

// CRUD Operations
function addProduct(productData) {
    const newProduct = {
        id: Date.now(),
        name: productData.name,
        description: productData.description,
        price: parseFloat(productData.price),
        image: productData.image,
        createdAt: new Date().toISOString()
    };
    appState.products.push(newProduct);
    stateManager.setState('products', appState.products);
    saveToLocalStorage();
    showProducts();
    showNotification('Product added successfully!', 'success');
}

function updateProduct(id, productData) {
    console.log('Updating product:', id, productData);
    // Ensure id is treated as a number for comparison
    const numericId = typeof id === 'string' ? parseFloat(id) : id;
    const index = appState.products.findIndex(p => {
        const productId = typeof p.id === 'string' ? parseFloat(p.id) : p.id;
        return productId === numericId;
    });
    console.log('Found product at index:', index);
    if (index !== -1) {
        // Ensure proper data types
        const updatedProduct = {
            ...appState.products[index],
            name: productData.name,
            description: productData.description,
            price: parseFloat(productData.price),
            image: productData.image
        };
        appState.products[index] = updatedProduct;
        stateManager.setState('products', appState.products);
        saveToLocalStorage();
        renderProducts();
        showNotification('Product updated successfully!', 'success');
        // Navigate back to products list
        showProducts();
    } else {
        console.error('Product not found:', id);
        showNotification('Product not found!', 'error');
    }
}

function deleteProduct(id) {
    if (confirm('Are you sure you want to delete this product?')) {
        appState.products = appState.products.filter(p => p.id !== id);
        stateManager.setState('products', appState.products);
        saveToLocalStorage();
        renderProducts();
        showNotification('Product deleted successfully!', 'success');
    }
}

// Rendering Functions
function renderProducts() {
    const container = document.getElementById('products-container');
    container.innerHTML = '';
    
    if (appState.products.length === 0) {
        container.innerHTML = '<div style="text-align: center; padding: 2rem;"><p>No products available. Add some products!</p></div>';
        return;
    }
    
    appState.products.forEach(product => {
        const productCard = document.createElement('div');
        productCard.className = 'product-card';
        productCard.innerHTML = `
            <img src="${product.image}" alt="${product.name}" class="product-image" onerror="this.src='https://via.placeholder.com/300x200?text=No+Image'">
            <div class="product-title">${product.name}</div>
            <div class="product-description">${product.description}</div>
            <div class="product-price">$${product.price.toFixed(2)}</div>
            <div class="actions">
                <button onclick="showProductDetails(${JSON.stringify(product).replace(/"/g, '&quot;')})">View Details</button>
                <button onclick="editProduct(${product.id})" class="btn-edit">Edit</button>
                <button onclick="deleteProduct(${product.id})" class="btn-delete">Delete</button>
            </div>
        `;
        container.appendChild(productCard);
    });
}

function renderProductDetails(product) {
    const container = document.getElementById('details-container');
    container.innerHTML = `
        <div class="product-detail-card">
            <img src="${product.image}" alt="${product.name}" class="product-image" onerror="this.src='https://via.placeholder.com/300x200?text=No+Image'">
            <h3>${product.name}</h3>
            <p class="description">${product.description}</p>
            <p class="price">$${product.price.toFixed(2)}</p>
            <div class="actions">
                <button onclick="editProduct(${product.id})" class="btn-edit">Edit</button>
                <button onclick="deleteProduct(${product.id})" class="btn-delete">Delete</button>
            </div>
        </div>
    `;
}

// Local Storage Functions
function saveToLocalStorage() {
    localStorage.setItem('products', JSON.stringify(appState.products));
    // Save compilation timestamp to detect recompilation
    if (!localStorage.getItem('compilationTimestamp')) {
        localStorage.setItem('compilationTimestamp', COMPILATION_TIMESTAMP);
        console.log('Saved compilation timestamp:', COMPILATION_TIMESTAMP);
    }
    console.log('Saved products to localStorage');
}

function loadFromLocalStorage() {
    const saved = localStorage.getItem('products');
    const savedTimestamp = localStorage.getItem('compilationTimestamp');
    
    console.log('loadFromLocalStorage - saved:', saved ? 'exists' : 'null');
    console.log('loadFromLocalStorage - savedTimestamp:', savedTimestamp);
    console.log('loadFromLocalStorage - currentTimestamp:', COMPILATION_TIMESTAMP);
    
    if (saved) {
        // Check if this is a recompilation (different timestamp)
        if (savedTimestamp && savedTimestamp !== COMPILATION_TIMESTAMP) {
            console.log('Recompilation detected, resetting to source products');
            localStorage.removeItem('products');
            localStorage.removeItem('compilationTimestamp');
            appState.products = products;
            stateManager.setState('products', appState.products);
        } else {
            // Same compilation, use saved data
            console.log('Loading saved products from localStorage');
            try {
                appState.products = JSON.parse(saved);
                stateManager.setState('products', appState.products);
            } catch (e) {
                console.error('Error parsing saved products:', e);
                appState.products = products;
                stateManager.setState('products', appState.products);
            }
        }
    } else {
        // No saved data, use initial products
        console.log('No saved data, using initial products');
        appState.products = products;
        stateManager.setState('products', appState.products);
    }
}

// Notification System
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${type === 'success' ? '#27ae60' : '#3498db'};
        color: white;
        padding: 1rem;
        border-radius: 8px;
        box-shadow: 0 4px 15px rgba(0,0,0,0.2);
        z-index: 1000;
        animation: slideIn 0.3s ease;
    `;
    notification.textContent = message;
    document.body.appendChild(notification);
    
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 300);
    }, 3000);
}

// Event Listeners
document.addEventListener('DOMContentLoaded', function() {
    loadFromLocalStorage();
    // Ensure products are loaded and rendered
    if (appState.products.length === 0) {
        appState.products = products;
    }
    showProducts();
    
    // Form submission with state management
    document.getElementById('product-form').addEventListener('submit', function(e) {
        e.preventDefault();
        console.log('Form submitted, editingProductId:', appState.editingProductId);
        const formData = new FormData(e.target);
        const productData = {
            name: formData.get('name'),
            description: formData.get('description'),
            price: formData.get('price'),
            image: formData.get('image')
        };
        console.log('Product data:', productData);
        
        // Check if we're in edit mode
        if (appState.editingProductId) {
            console.log('In edit mode, updating product:', appState.editingProductId);
            updateProduct(appState.editingProductId, productData);
            appState.editingProductId = null; // Reset edit mode
            // Update button text
            const submitBtn = e.target.querySelector('button[type="submit"]');
            if (submitBtn) submitBtn.textContent = '➕ Add Product';
        } else {
            console.log('In add mode, adding new product');
            addProduct(productData);
        }
        
        e.target.reset();
    });
});

// Edit product function
function editProduct(id) {
    console.log('Editing product:', id);
    // Ensure id is treated as a number for comparison
    const numericId = typeof id === 'string' ? parseFloat(id) : id;
    const product = appState.products.find(p => {
        const productId = typeof p.id === 'string' ? parseFloat(p.id) : p.id;
        return productId === numericId;
    });
    console.log('Found product:', product);
    if (product) {
        // Set edit mode
        appState.editingProductId = numericId;
        console.log('Set editingProductId:', appState.editingProductId);
        
        // Navigate to add form (but don't call showAddProduct to avoid reset)
        navigationManager.navigateTo('add-product');
        appState.currentView = 'add';
        
        // Populate form with product data
        document.getElementById('name').value = product.name;
        document.getElementById('description').value = product.description;
        document.getElementById('price').value = product.price;
        document.getElementById('image').value = product.image;
        
        // Update button text
        const submitBtn = document.querySelector('#product-form button[type="submit"]');
        if (submitBtn) {
            submitBtn.textContent = 'Update Product';
            console.log('Updated button text to: Update Product');
        }
    } else {
        console.error('Product not found for editing:', id);
    }
}

// Add CSS animations
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from { transform: translateX(100%); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
    @keyframes slideOut {
        from { transform: translateX(0); opacity: 1; }
        to { transform: translateX(100%); opacity: 0; }
    }
`;
document.head.appendChild(style);
// Generated from TypeScript file
// Generated from TypeScript file
// Generated from TypeScript file

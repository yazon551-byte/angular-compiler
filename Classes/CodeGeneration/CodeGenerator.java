package Classes.CodeGeneration;

import Classes.ASTNodeClasses.FileStructure.*;
import Classes.ASTNodeClasses.ComponentSpecific.*;
import Classes.ASTNodeClasses.DeclarationsAndStatements.*;
import Classes.ASTNodeClasses.Expressions.*;
import Classes.ASTNodeClasses.Statements.*;
import Classes.ASTNodeClasses.HelperStructure.ObjectPropertyNode;
import java.util.*;

public class CodeGenerator {
    private StringBuilder htmlOutput;
    private StringBuilder cssOutput;
    private StringBuilder jsOutput;
    private Map<String, Object> componentState;
    private StateManager stateManager;
    private NavigationManager navigationManager;
    
    public CodeGenerator() {
        this.htmlOutput = new StringBuilder();
        this.cssOutput = new StringBuilder();
        this.jsOutput = new StringBuilder();
        this.componentState = new HashMap<>();
        this.stateManager = StateManager.getInstance();
        this.navigationManager = new NavigationManager();
    }
    
    public void generateCode(FileNode ast) {
        if (ast instanceof AngularComponentFileNode) {
            generateAngularComponent((AngularComponentFileNode) ast);
        } else if (ast instanceof PlainTsFileNode) {
            generatePlainTypeScript((PlainTsFileNode) ast);
        }
    }
    
    private void generateAngularComponent(AngularComponentFileNode component) {
        // Generate HTML
        generateHTML(component);
        
        // Generate CSS
        generateCSS(component);
        
        // Generate JavaScript
        generateJavaScript(component);
    }
    
    private void generateHTML(AngularComponentFileNode component) {
        htmlOutput.append("<!DOCTYPE html>\n");
        htmlOutput.append("<html lang=\"en\">\n");
        htmlOutput.append("<head>\n");
        htmlOutput.append("    <meta charset=\"UTF-8\">\n");
        htmlOutput.append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        htmlOutput.append("    <title>Angular Compiler - Product Management System</title>\n");
        htmlOutput.append("    <link rel=\"stylesheet\" href=\"styles.css\">\n");
        htmlOutput.append("</head>\n");
        htmlOutput.append("<body>\n");
        
        // Generate component template
        if (component.getDecoratedClasses() != null && !component.getDecoratedClasses().isEmpty()) {
            for (DecoratedClassNode decoratedClass : component.getDecoratedClasses()) {
                generateComponentTemplate(decoratedClass);
            }
        }
        
        // Add cache-busting timestamp to prevent browser caching issues
        long timestamp = System.currentTimeMillis();
        htmlOutput.append("    <script src=\"script.js?v=").append(timestamp).append("\"></script>\n");
        htmlOutput.append("</body>\n");
        htmlOutput.append("</html>\n");
    }
    
    private void generateComponentTemplate(DecoratedClassNode decoratedClass) {
        DecoratorDeclarationNode decorator = decoratedClass.getDecorator();
        ComponentConfigNode config = decorator != null ? decorator.getConfig() : null;
        
        // Extract component properties from the AST
        String title = "Product Management System"; // Default title
        List<Object> products = new ArrayList<>(); // Default empty products list
        
        // Read properties from the decorated class
        ClassDeclarationNode classNode = decoratedClass.getClassNode();
        if (classNode != null && classNode.getMembers() != null) {
            for (ClassMemberNode member : classNode.getMembers()) {
                if (member instanceof VariableDeclarationNode) {
                    VariableDeclarationNode varNode = (VariableDeclarationNode) member;
                    if (varNode.getIdentifier().equals("title")) {
                        if (varNode.getInitializer() != null) {
                            title = varNode.getInitializer().toString().replaceAll("['\"]", "");
                        }
                    } else if (varNode.getIdentifier().equals("products")) {
                        if (varNode.getInitializer() != null) {
                            // Parse the products array from the AST
                            products = parseProductsFromAST(varNode.getInitializer());
                        }
                    }
                }
            }
        }
        
        if (config != null) {
            // Generate component HTML structure
            htmlOutput.append("    <div id=\"app\">\n");
            htmlOutput.append("        <header>\n");
            htmlOutput.append("            <h1>Product Management System</h1>\n");
            htmlOutput.append("            <nav>\n");
            htmlOutput.append("                <a href=\"#\" onclick=\"navigationManager.navigateTo('add-product')\">➕ Add Product</a>\n");
            htmlOutput.append("                <a href=\"#\" onclick=\"navigationManager.navigateTo('products')\">📦 View Products</a>\n");
            htmlOutput.append("            </nav>\n");
            htmlOutput.append("        </header>\n");
            htmlOutput.append("        <main>\n");
            htmlOutput.append("            <div id=\"add-product-form\" style=\"display: none;\">\n");
            htmlOutput.append("                <h2>➕ Add New Product</h2>\n");
            htmlOutput.append("                <form id=\"product-form\">\n");
            htmlOutput.append("                    <div class=\"form-group\">\n");
            htmlOutput.append("                        <label for=\"name\">Product Name:</label>\n");
            htmlOutput.append("                        <input type=\"text\" id=\"name\" name=\"name\" required>\n");
            htmlOutput.append("                    </div>\n");
            htmlOutput.append("                    <div class=\"form-group\">\n");
            htmlOutput.append("                        <label for=\"description\">Description:</label>\n");
            htmlOutput.append("                        <textarea id=\"description\" name=\"description\" required></textarea>\n");
            htmlOutput.append("                    </div>\n");
            htmlOutput.append("                    <div class=\"form-group\">\n");
            htmlOutput.append("                        <label for=\"price\">Price:</label>\n");
            htmlOutput.append("                        <input type=\"number\" id=\"price\" name=\"price\" step=\"0.01\" required>\n");
            htmlOutput.append("                    </div>\n");
            htmlOutput.append("                    <div class=\"form-group\">\n");
            htmlOutput.append("                        <label for=\"image\">Image URL:</label>\n");
            htmlOutput.append("                        <input type=\"url\" id=\"image\" name=\"image\" required>\n");
            htmlOutput.append("                    </div>\n");
            htmlOutput.append("                    <button type=\"submit\">➕ Add Product</button>\n");
            htmlOutput.append("                    <button type=\"button\" onclick=\"navigationManager.navigateTo('products')\">Cancel</button>\n");
            htmlOutput.append("                </form>\n");
            htmlOutput.append("            </div>\n");
            htmlOutput.append("            <div id=\"products-list\">\n");
            htmlOutput.append("                <h2>Products</h2>\n");
            htmlOutput.append("                <div id=\"products-container\"></div>\n");
            htmlOutput.append("            </div>\n");
            htmlOutput.append("            <div id=\"product-details\" style=\"display: none;\">\n");
            htmlOutput.append("                <h2>Product Details</h2>\n");
            htmlOutput.append("                <div id=\"details-container\"></div>\n");
            htmlOutput.append("                <button onclick=\"navigationManager.navigateTo('products')\">Back to Products</button>\n");
            htmlOutput.append("            </div>\n");
            htmlOutput.append("        </main>\n");
            htmlOutput.append("        <footer>\n");
            htmlOutput.append("            <p>Generated by Angular Compiler - Compiler 2 Project</p>\n");
            htmlOutput.append("        </footer>\n");
            htmlOutput.append("    </div>\n");
        }
        
        // Store the extracted data for JavaScript generation
        componentState.put("title", title);
        componentState.put("products", products);
    }
    
    private List<Object> parseProductsFromAST(ExpressionNode initializer) {
        List<Object> products = new ArrayList<>();
        
        if (initializer instanceof ArrayLiteralExprNode) {
            ArrayLiteralExprNode arrayNode = (ArrayLiteralExprNode) initializer;
            for (ExpressionNode element : arrayNode.getElements()) {
                if (element instanceof ObjectLiteralExprNode) {
                    Object product = parseObjectLiteral((ObjectLiteralExprNode) element);
                    if (product != null) {
                        products.add(product);
                    }
                }
            }
        }
        
        return products;
    }
    
    private Object parseObjectLiteral(ObjectLiteralExprNode objectNode) {
        Map<String, Object> product = new HashMap<>();
        
        for (ObjectPropertyNode property : objectNode.getProperties()) {
            String key = property.getKey();
            ExpressionNode value = property.getValue();
            
            if (value instanceof LiteralExprNode) {
                LiteralExprNode literal = (LiteralExprNode) value;
                if (literal.getType().equals("string")) {
                    product.put(key, literal.getValue().replaceAll("['\"]", ""));
                } else if (literal.getType().equals("number")) {
                    product.put(key, Double.parseDouble(literal.getValue()));
                } else if (literal.getType().equals("boolean")) {
                    product.put(key, Boolean.parseBoolean(literal.getValue()));
                }
            }
        }
        
        return product;
    }
    
    private String extractProductsAsJSON(List<Object> products) {
        if (products.isEmpty()) {
            return "[]";
        }
        
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < products.size(); i++) {
            if (i > 0) json.append(",");
            Object product = products.get(i);
            if (product instanceof Map) {
                json.append(convertMapToJSON((Map<String, Object>) product));
            } else {
                json.append(product.toString());
            }
        }
        json.append("]");
        return json.toString();
    }
    
    private String convertMapToJSON(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) json.append(",");
            json.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else {
                json.append(value);
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }
    
    private void generateCSS(AngularComponentFileNode component) {
        cssOutput.append("/* Generated CSS - Angular Compiler Output */\n");
        cssOutput.append("* {\n");
        cssOutput.append("    margin: 0;\n");
        cssOutput.append("    padding: 0;\n");
        cssOutput.append("    box-sizing: border-box;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("body {\n");
        cssOutput.append("    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n");
        cssOutput.append("    line-height: 1.6;\n");
        cssOutput.append("    color: #333;\n");
        cssOutput.append("    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n");
        cssOutput.append("    min-height: 100vh;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("#app {\n");
        cssOutput.append("    max-width: 1200px;\n");
        cssOutput.append("    margin: 0 auto;\n");
        cssOutput.append("    padding: 20px;\n");
        cssOutput.append("    min-height: 100vh;\n");
        cssOutput.append("    display: flex;\n");
        cssOutput.append("    flex-direction: column;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("header {\n");
        cssOutput.append("    background: rgba(255, 255, 255, 0.95);\n");
        cssOutput.append("    color: #2c3e50;\n");
        cssOutput.append("    padding: 1.5rem;\n");
        cssOutput.append("    border-radius: 15px;\n");
        cssOutput.append("    margin-bottom: 2rem;\n");
        cssOutput.append("    box-shadow: 0 8px 32px rgba(0,0,0,0.1);\n");
        cssOutput.append("    backdrop-filter: blur(10px);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("header h1 {\n");
        cssOutput.append("    margin-bottom: 1rem;\n");
        cssOutput.append("    font-size: 2.5rem;\n");
        cssOutput.append("    text-align: center;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("nav {\n");
        cssOutput.append("    text-align: center;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("nav a {\n");
        cssOutput.append("    color: white;\n");
        cssOutput.append("    text-decoration: none;\n");
        cssOutput.append("    margin: 0 1rem;\n");
        cssOutput.append("    padding: 0.75rem 1.5rem;\n");
        cssOutput.append("    border-radius: 25px;\n");
        cssOutput.append("    background: linear-gradient(45deg, #3498db, #2980b9);\n");
        cssOutput.append("    transition: all 0.3s ease;\n");
        cssOutput.append("    display: inline-block;\n");
        cssOutput.append("    box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("nav a:hover {\n");
        cssOutput.append("    transform: translateY(-2px);\n");
        cssOutput.append("    box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("main {\n");
        cssOutput.append("    flex: 1;\n");
        cssOutput.append("    background: rgba(255, 255, 255, 0.95);\n");
        cssOutput.append("    padding: 2rem;\n");
        cssOutput.append("    border-radius: 15px;\n");
        cssOutput.append("    box-shadow: 0 8px 32px rgba(0,0,0,0.1);\n");
        cssOutput.append("    backdrop-filter: blur(10px);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".form-group {\n");
        cssOutput.append("    margin-bottom: 1.5rem;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".form-group label {\n");
        cssOutput.append("    display: block;\n");
        cssOutput.append("    margin-bottom: 0.5rem;\n");
        cssOutput.append("    font-weight: bold;\n");
        cssOutput.append("    color: #2c3e50;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".form-group input,\n");
        cssOutput.append(".form-group textarea {\n");
        cssOutput.append("    width: 100%;\n");
        cssOutput.append("    padding: 0.75rem;\n");
        cssOutput.append("    border: 2px solid #e0e0e0;\n");
        cssOutput.append("    border-radius: 8px;\n");
        cssOutput.append("    font-size: 1rem;\n");
        cssOutput.append("    transition: border-color 0.3s ease;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".form-group input:focus,\n");
        cssOutput.append(".form-group textarea:focus {\n");
        cssOutput.append("    outline: none;\n");
        cssOutput.append("    border-color: #3498db;\n");
        cssOutput.append("    box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("button {\n");
        cssOutput.append("    background: linear-gradient(45deg, #3498db, #2980b9);\n");
        cssOutput.append("    color: white;\n");
        cssOutput.append("    padding: 0.75rem 1.5rem;\n");
        cssOutput.append("    border: none;\n");
        cssOutput.append("    border-radius: 8px;\n");
        cssOutput.append("    cursor: pointer;\n");
        cssOutput.append("    font-size: 1rem;\n");
        cssOutput.append("    transition: all 0.3s ease;\n");
        cssOutput.append("    margin-right: 0.5rem;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("button:hover {\n");
        cssOutput.append("    transform: translateY(-2px);\n");
        cssOutput.append("    box-shadow: 0 4px 15px rgba(52, 152, 219, 0.3);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-card {\n");
        cssOutput.append("    background: white;\n");
        cssOutput.append("    border-radius: 15px;\n");
        cssOutput.append("    padding: 1.5rem;\n");
        cssOutput.append("    margin-bottom: 1.5rem;\n");
        cssOutput.append("    box-shadow: 0 4px 15px rgba(0,0,0,0.1);\n");
        cssOutput.append("    cursor: pointer;\n");
        cssOutput.append("    transition: all 0.3s ease;\n");
        cssOutput.append("    border: 1px solid #e0e0e0;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-card:hover {\n");
        cssOutput.append("    transform: translateY(-5px);\n");
        cssOutput.append("    box-shadow: 0 8px 25px rgba(0,0,0,0.15);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-image {\n");
        cssOutput.append("    width: 100%;\n");
        cssOutput.append("    height: 350px;\n");
        cssOutput.append("    object-fit: cover;\n");
        cssOutput.append("    border-radius: 10px;\n");
        cssOutput.append("    margin-bottom: 1rem;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-title {\n");
        cssOutput.append("    font-size: 1.3rem;\n");
        cssOutput.append("    font-weight: bold;\n");
        cssOutput.append("    margin-bottom: 0.5rem;\n");
        cssOutput.append("    color: #2c3e50;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-price {\n");
        cssOutput.append("    color: #e74c3c;\n");
        cssOutput.append("    font-weight: bold;\n");
        cssOutput.append("    font-size: 1.2rem;\n");
        cssOutput.append("    margin-bottom: 0.5rem;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".product-description {\n");
        cssOutput.append("    color: #666;\n");
        cssOutput.append("    margin-bottom: 1rem;\n");
        cssOutput.append("    line-height: 1.5;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".actions {\n");
        cssOutput.append("    display: flex;\n");
        cssOutput.append("    gap: 0.5rem;\n");
        cssOutput.append("    flex-wrap: wrap;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".btn-edit {\n");
        cssOutput.append("    background: linear-gradient(45deg, #f39c12, #e67e22);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append(".btn-delete {\n");
        cssOutput.append("    background: linear-gradient(45deg, #e74c3c, #c0392b);\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("footer {\n");
        cssOutput.append("    text-align: center;\n");
        cssOutput.append("    padding: 1rem;\n");
        cssOutput.append("    color: white;\n");
        cssOutput.append("    margin-top: 2rem;\n");
        cssOutput.append("}\n\n");
        
        cssOutput.append("@media (max-width: 768px) {\n");
        cssOutput.append("    #app {\n");
        cssOutput.append("        padding: 10px;\n");
        cssOutput.append("    }\n");
        cssOutput.append("    header h1 {\n");
        cssOutput.append("        font-size: 2rem;\n");
        cssOutput.append("    }\n");
        cssOutput.append("    nav a {\n");
        cssOutput.append("        display: block;\n");
        cssOutput.append("        margin: 0.5rem 0;\n");
        cssOutput.append("    }\n");
        cssOutput.append("}\n");
    }
    
    private void generateJavaScript(AngularComponentFileNode component) {
        // Add state management code
        jsOutput.append(stateManager.generateStateManagementCode());
        
        // Add navigation code
        jsOutput.append(navigationManager.generateNavigationCode());
        
        jsOutput.append("// Product Management System\n");
        
        // Add compilation timestamp to detect recompilation
        jsOutput.append("const COMPILATION_TIMESTAMP = '").append(System.currentTimeMillis()).append("';\n");
        
        // Initialize products with data from the component
        List<Object> extractedProducts = (List<Object>) componentState.get("products");
        if (extractedProducts != null && !extractedProducts.isEmpty()) {
            jsOutput.append("let products = ").append(extractProductsAsJSON(extractedProducts)).append(";\n");
        } else {
            jsOutput.append("let products = [];\n");
        }
        
        jsOutput.append("let currentProduct = null;\n\n");
        
        // Enhanced state management
        jsOutput.append("// Enhanced State Management\n");
        jsOutput.append("const appState = {\n");
        jsOutput.append("    products: products,\n");
        jsOutput.append("    currentView: 'products',\n");
        jsOutput.append("    currentProduct: null,\n");
        jsOutput.append("    isLoading: false,\n");
        jsOutput.append("    editingProductId: null\n");
        jsOutput.append("};\n\n");
        
        // Navigation functions
        jsOutput.append("// Navigation functions\n");
        jsOutput.append("function showAddProduct() {\n");
        jsOutput.append("    navigationManager.navigateTo('add-product');\n");
        jsOutput.append("    appState.currentView = 'add';\n");
        jsOutput.append("    // Reset edit mode when switching to add mode\n");
        jsOutput.append("    appState.editingProductId = null;\n");
        jsOutput.append("    // Reset button text\n");
        jsOutput.append("    const submitBtn = document.querySelector('#product-form button[type=\"submit\"]');\n");
        jsOutput.append("    if (submitBtn) submitBtn.textContent = '➕ Add Product';\n");
        jsOutput.append("    // Clear form\n");
        jsOutput.append("    const form = document.getElementById('product-form');\n");
        jsOutput.append("    if (form) form.reset();\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function showProducts() {\n");
        jsOutput.append("    navigationManager.navigateTo('products');\n");
        jsOutput.append("    appState.currentView = 'products';\n");
        jsOutput.append("    // Ensure products are rendered after navigation\n");
        jsOutput.append("    setTimeout(() => renderProducts(), 10);\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function showProductDetails(product) {\n");
        jsOutput.append("    navigationManager.navigateTo('product-details');\n");
        jsOutput.append("    appState.currentProduct = product;\n");
        jsOutput.append("    appState.currentView = 'details';\n");
        jsOutput.append("    renderProductDetails(product);\n");
        jsOutput.append("}\n\n");
        
        // CRUD operations
        jsOutput.append("// CRUD Operations\n");
        jsOutput.append("function addProduct(productData) {\n");
        jsOutput.append("    const newProduct = {\n");
        jsOutput.append("        id: Date.now(),\n");
        jsOutput.append("        name: productData.name,\n");
        jsOutput.append("        description: productData.description,\n");
        jsOutput.append("        price: parseFloat(productData.price),\n");
        jsOutput.append("        image: productData.image,\n");
        jsOutput.append("        createdAt: new Date().toISOString()\n");
        jsOutput.append("    };\n");
        jsOutput.append("    appState.products.push(newProduct);\n");
        jsOutput.append("    stateManager.setState('products', appState.products);\n");
        jsOutput.append("    saveToLocalStorage();\n");
        jsOutput.append("    showProducts();\n");
        jsOutput.append("    showNotification('Product added successfully!', 'success');\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function updateProduct(id, productData) {\n");
        jsOutput.append("    console.log('Updating product:', id, productData);\n");
        jsOutput.append("    // Ensure id is treated as a number for comparison\n");
        jsOutput.append("    const numericId = typeof id === 'string' ? parseFloat(id) : id;\n");
        jsOutput.append("    const index = appState.products.findIndex(p => {\n");
        jsOutput.append("        const productId = typeof p.id === 'string' ? parseFloat(p.id) : p.id;\n");
        jsOutput.append("        return productId === numericId;\n");
        jsOutput.append("    });\n");
        jsOutput.append("    console.log('Found product at index:', index);\n");
        jsOutput.append("    if (index !== -1) {\n");
        jsOutput.append("        // Ensure proper data types\n");
        jsOutput.append("        const updatedProduct = {\n");
        jsOutput.append("            ...appState.products[index],\n");
        jsOutput.append("            name: productData.name,\n");
        jsOutput.append("            description: productData.description,\n");
        jsOutput.append("            price: parseFloat(productData.price),\n");
        jsOutput.append("            image: productData.image\n");
        jsOutput.append("        };\n");
        jsOutput.append("        appState.products[index] = updatedProduct;\n");
        jsOutput.append("        stateManager.setState('products', appState.products);\n");
        jsOutput.append("        saveToLocalStorage();\n");
        jsOutput.append("        renderProducts();\n");
        jsOutput.append("        showNotification('Product updated successfully!', 'success');\n");
        jsOutput.append("        // Navigate back to products list\n");
        jsOutput.append("        showProducts();\n");
        jsOutput.append("    } else {\n");
        jsOutput.append("        console.error('Product not found:', id);\n");
        jsOutput.append("        showNotification('Product not found!', 'error');\n");
        jsOutput.append("    }\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function deleteProduct(id) {\n");
        jsOutput.append("    if (confirm('Are you sure you want to delete this product?')) {\n");
        jsOutput.append("        appState.products = appState.products.filter(p => p.id !== id);\n");
        jsOutput.append("        stateManager.setState('products', appState.products);\n");
        jsOutput.append("        saveToLocalStorage();\n");
        jsOutput.append("        renderProducts();\n");
        jsOutput.append("        showNotification('Product deleted successfully!', 'success');\n");
        jsOutput.append("    }\n");
        jsOutput.append("}\n\n");
        
        // Rendering functions
        jsOutput.append("// Rendering Functions\n");
        jsOutput.append("function renderProducts() {\n");
        jsOutput.append("    const container = document.getElementById('products-container');\n");
        jsOutput.append("    container.innerHTML = '';\n");
        jsOutput.append("    \n");
        jsOutput.append("    if (appState.products.length === 0) {\n");
        jsOutput.append("        container.innerHTML = '<div style=\"text-align: center; padding: 2rem;\"><p>No products available. Add some products!</p></div>';\n");
        jsOutput.append("        return;\n");
        jsOutput.append("    }\n");
        jsOutput.append("    \n");
        jsOutput.append("    appState.products.forEach(product => {\n");
        jsOutput.append("        const productCard = document.createElement('div');\n");
        jsOutput.append("        productCard.className = 'product-card';\n");
        jsOutput.append("        productCard.innerHTML = `\n");
        jsOutput.append("            <img src=\"${product.image}\" alt=\"${product.name}\" class=\"product-image\" onerror=\"this.src='https://via.placeholder.com/300x200?text=No+Image'\">\n");
        jsOutput.append("            <div class=\"product-title\">${product.name}</div>\n");
        jsOutput.append("            <div class=\"product-description\">${product.description}</div>\n");
        jsOutput.append("            <div class=\"product-price\">$${product.price.toFixed(2)}</div>\n");
        jsOutput.append("            <div class=\"actions\">\n");
        jsOutput.append("                <button onclick=\"showProductDetails(${JSON.stringify(product).replace(/\"/g, '&quot;')})\">View Details</button>\n");
        jsOutput.append("                <button onclick=\"editProduct(${product.id})\" class=\"btn-edit\">Edit</button>\n");
        jsOutput.append("                <button onclick=\"deleteProduct(${product.id})\" class=\"btn-delete\">Delete</button>\n");
        jsOutput.append("            </div>\n");
        jsOutput.append("        `;\n");
        jsOutput.append("        container.appendChild(productCard);\n");
        jsOutput.append("    });\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function renderProductDetails(product) {\n");
        jsOutput.append("    const container = document.getElementById('details-container');\n");
        jsOutput.append("    container.innerHTML = `\n");
        jsOutput.append("        <div class=\"product-detail-card\">\n");
        jsOutput.append("            <img src=\"${product.image}\" alt=\"${product.name}\" class=\"product-image\" onerror=\"this.src='https://via.placeholder.com/300x200?text=No+Image'\">\n");
        jsOutput.append("            <h3>${product.name}</h3>\n");
        jsOutput.append("            <p class=\"description\">${product.description}</p>\n");
        jsOutput.append("            <p class=\"price\">$${product.price.toFixed(2)}</p>\n");
        jsOutput.append("            <div class=\"actions\">\n");
        jsOutput.append("                <button onclick=\"editProduct(${product.id})\" class=\"btn-edit\">Edit</button>\n");
        jsOutput.append("                <button onclick=\"deleteProduct(${product.id})\" class=\"btn-delete\">Delete</button>\n");
        jsOutput.append("            </div>\n");
        jsOutput.append("        </div>\n");
        jsOutput.append("    `;\n");
        jsOutput.append("}\n\n");
        
        // Local storage functions
        jsOutput.append("// Local Storage Functions\n");
        jsOutput.append("function saveToLocalStorage() {\n");
        jsOutput.append("    localStorage.setItem('products', JSON.stringify(appState.products));\n");
        jsOutput.append("    // Save compilation timestamp to detect recompilation\n");
        jsOutput.append("    if (!localStorage.getItem('compilationTimestamp')) {\n");
        jsOutput.append("        localStorage.setItem('compilationTimestamp', COMPILATION_TIMESTAMP);\n");
        jsOutput.append("        console.log('Saved compilation timestamp:', COMPILATION_TIMESTAMP);\n");
        jsOutput.append("    }\n");
        jsOutput.append("    console.log('Saved products to localStorage');\n");
        jsOutput.append("}\n\n");
        
        jsOutput.append("function loadFromLocalStorage() {\n");
        jsOutput.append("    const saved = localStorage.getItem('products');\n");
        jsOutput.append("    const savedTimestamp = localStorage.getItem('compilationTimestamp');\n");
        jsOutput.append("    \n");
        jsOutput.append("    console.log('loadFromLocalStorage - saved:', saved ? 'exists' : 'null');\n");
        jsOutput.append("    console.log('loadFromLocalStorage - savedTimestamp:', savedTimestamp);\n");
        jsOutput.append("    console.log('loadFromLocalStorage - currentTimestamp:', COMPILATION_TIMESTAMP);\n");
        jsOutput.append("    \n");
        jsOutput.append("    if (saved) {\n");
        jsOutput.append("        // Check if this is a recompilation (different timestamp)\n");
        jsOutput.append("        if (savedTimestamp && savedTimestamp !== COMPILATION_TIMESTAMP) {\n");
        jsOutput.append("            console.log('Recompilation detected, resetting to source products');\n");
        jsOutput.append("            localStorage.removeItem('products');\n");
        jsOutput.append("            localStorage.removeItem('compilationTimestamp');\n");
        jsOutput.append("            appState.products = products;\n");
        jsOutput.append("            stateManager.setState('products', appState.products);\n");
        jsOutput.append("        } else {\n");
        jsOutput.append("            // Same compilation, use saved data\n");
        jsOutput.append("            console.log('Loading saved products from localStorage');\n");
        jsOutput.append("            try {\n");
        jsOutput.append("                appState.products = JSON.parse(saved);\n");
        jsOutput.append("                stateManager.setState('products', appState.products);\n");
        jsOutput.append("            } catch (e) {\n");
        jsOutput.append("                console.error('Error parsing saved products:', e);\n");
        jsOutput.append("                appState.products = products;\n");
        jsOutput.append("                stateManager.setState('products', appState.products);\n");
        jsOutput.append("            }\n");
        jsOutput.append("        }\n");
        jsOutput.append("    } else {\n");
        jsOutput.append("        // No saved data, use initial products\n");
        jsOutput.append("        console.log('No saved data, using initial products');\n");
        jsOutput.append("        appState.products = products;\n");
        jsOutput.append("        stateManager.setState('products', appState.products);\n");
        jsOutput.append("    }\n");
        jsOutput.append("}\n\n");
        
        // Notification system
        jsOutput.append("// Notification System\n");
        jsOutput.append("function showNotification(message, type = 'info') {\n");
        jsOutput.append("    const notification = document.createElement('div');\n");
        jsOutput.append("    notification.style.cssText = `\n");
        jsOutput.append("        position: fixed;\n");
        jsOutput.append("        top: 20px;\n");
        jsOutput.append("        right: 20px;\n");
        jsOutput.append("        background: ${type === 'success' ? '#27ae60' : '#3498db'};\n");
        jsOutput.append("        color: white;\n");
        jsOutput.append("        padding: 1rem;\n");
        jsOutput.append("        border-radius: 8px;\n");
        jsOutput.append("        box-shadow: 0 4px 15px rgba(0,0,0,0.2);\n");
        jsOutput.append("        z-index: 1000;\n");
        jsOutput.append("        animation: slideIn 0.3s ease;\n");
        jsOutput.append("    `;\n");
        jsOutput.append("    notification.textContent = message;\n");
        jsOutput.append("    document.body.appendChild(notification);\n");
        jsOutput.append("    \n");
        jsOutput.append("    setTimeout(() => {\n");
        jsOutput.append("        notification.style.animation = 'slideOut 0.3s ease';\n");
        jsOutput.append("        setTimeout(() => {\n");
        jsOutput.append("            document.body.removeChild(notification);\n");
        jsOutput.append("        }, 300);\n");
        jsOutput.append("    }, 3000);\n");
        jsOutput.append("}\n\n");
        
        // Event listeners
        jsOutput.append("// Event Listeners\n");
        jsOutput.append("document.addEventListener('DOMContentLoaded', function() {\n");
        jsOutput.append("    loadFromLocalStorage();\n");
        jsOutput.append("    // Ensure products are loaded and rendered\n");
        jsOutput.append("    if (appState.products.length === 0) {\n");
        jsOutput.append("        appState.products = products;\n");
        jsOutput.append("    }\n");
        jsOutput.append("    showProducts();\n");
        jsOutput.append("    \n");
        jsOutput.append("    // Form submission with state management\n");
        jsOutput.append("    document.getElementById('product-form').addEventListener('submit', function(e) {\n");
        jsOutput.append("        e.preventDefault();\n");
        jsOutput.append("        console.log('Form submitted, editingProductId:', appState.editingProductId);\n");
        jsOutput.append("        const formData = new FormData(e.target);\n");
        jsOutput.append("        const productData = {\n");
        jsOutput.append("            name: formData.get('name'),\n");
        jsOutput.append("            description: formData.get('description'),\n");
        jsOutput.append("            price: formData.get('price'),\n");
        jsOutput.append("            image: formData.get('image')\n");
        jsOutput.append("        };\n");
        jsOutput.append("        console.log('Product data:', productData);\n");
        jsOutput.append("        \n");
        jsOutput.append("        // Check if we're in edit mode\n");
        jsOutput.append("        if (appState.editingProductId) {\n");
        jsOutput.append("            console.log('In edit mode, updating product:', appState.editingProductId);\n");
        jsOutput.append("            updateProduct(appState.editingProductId, productData);\n");
        jsOutput.append("            appState.editingProductId = null; // Reset edit mode\n");
        jsOutput.append("            // Update button text\n");
        jsOutput.append("            const submitBtn = e.target.querySelector('button[type=\"submit\"]');\n");
        jsOutput.append("            if (submitBtn) submitBtn.textContent = '➕ Add Product';\n");
        jsOutput.append("        } else {\n");
        jsOutput.append("            console.log('In add mode, adding new product');\n");
        jsOutput.append("            addProduct(productData);\n");
        jsOutput.append("        }\n");
        jsOutput.append("        \n");
        jsOutput.append("        e.target.reset();\n");
        jsOutput.append("    });\n");
        jsOutput.append("});\n\n");
        
        // Edit product function
        jsOutput.append("// Edit product function\n");
        jsOutput.append("function editProduct(id) {\n");
        jsOutput.append("    console.log('Editing product:', id);\n");
        jsOutput.append("    // Ensure id is treated as a number for comparison\n");
        jsOutput.append("    const numericId = typeof id === 'string' ? parseFloat(id) : id;\n");
        jsOutput.append("    const product = appState.products.find(p => {\n");
        jsOutput.append("        const productId = typeof p.id === 'string' ? parseFloat(p.id) : p.id;\n");
        jsOutput.append("        return productId === numericId;\n");
        jsOutput.append("    });\n");
        jsOutput.append("    console.log('Found product:', product);\n");
        jsOutput.append("    if (product) {\n");
        jsOutput.append("        // Set edit mode\n");
        jsOutput.append("        appState.editingProductId = numericId;\n");
        jsOutput.append("        console.log('Set editingProductId:', appState.editingProductId);\n");
        jsOutput.append("        \n");
        jsOutput.append("        // Navigate to add form (but don't call showAddProduct to avoid reset)\n");
        jsOutput.append("        navigationManager.navigateTo('add-product');\n");
        jsOutput.append("        appState.currentView = 'add';\n");
        jsOutput.append("        \n");
        jsOutput.append("        // Populate form with product data\n");
        jsOutput.append("        document.getElementById('name').value = product.name;\n");
        jsOutput.append("        document.getElementById('description').value = product.description;\n");
        jsOutput.append("        document.getElementById('price').value = product.price;\n");
        jsOutput.append("        document.getElementById('image').value = product.image;\n");
        jsOutput.append("        \n");
        jsOutput.append("        // Update button text\n");
        jsOutput.append("        const submitBtn = document.querySelector('#product-form button[type=\"submit\"]');\n");
        jsOutput.append("        if (submitBtn) {\n");
        jsOutput.append("            submitBtn.textContent = 'Update Product';\n");
        jsOutput.append("            console.log('Updated button text to: Update Product');\n");
        jsOutput.append("        }\n");
        jsOutput.append("    } else {\n");
        jsOutput.append("        console.error('Product not found for editing:', id);\n");
        jsOutput.append("    }\n");
        jsOutput.append("}\n\n");
        
        // CSS animations
        jsOutput.append("// Add CSS animations\n");
        jsOutput.append("const style = document.createElement('style');\n");
        jsOutput.append("style.textContent = `\n");
        jsOutput.append("    @keyframes slideIn {\n");
        jsOutput.append("        from { transform: translateX(100%); opacity: 0; }\n");
        jsOutput.append("        to { transform: translateX(0); opacity: 1; }\n");
        jsOutput.append("    }\n");
        jsOutput.append("    @keyframes slideOut {\n");
        jsOutput.append("        from { transform: translateX(0); opacity: 1; }\n");
        jsOutput.append("        to { transform: translateX(100%); opacity: 0; }\n");
        jsOutput.append("    }\n");
        jsOutput.append("`;\n");
        jsOutput.append("document.head.appendChild(style);\n");
    }
    
    private void generatePlainTypeScript(PlainTsFileNode tsFile) {
        // Generate JavaScript for plain TypeScript files
        jsOutput.append("// Generated from TypeScript file\n");
        // Add TypeScript to JavaScript conversion logic here
    }
    
    public String getHTMLOutput() {
        return htmlOutput.toString();
    }
    
    public String getCSSOutput() {
        return cssOutput.toString();
    }
    
    public String getJSOutput() {
        return jsOutput.toString();
    }
    
    public void writeOutputFiles(String basePath) {
        try {
            java.nio.file.Files.write(java.nio.file.Paths.get(basePath + "/index.html"), 
                htmlOutput.toString().getBytes());
            java.nio.file.Files.write(java.nio.file.Paths.get(basePath + "/styles.css"), 
                cssOutput.toString().getBytes());
            java.nio.file.Files.write(java.nio.file.Paths.get(basePath + "/script.js"), 
                jsOutput.toString().getBytes());
        } catch (java.io.IOException e) {
            System.err.println("Error writing output files: " + e.getMessage());
        }
    }
} 
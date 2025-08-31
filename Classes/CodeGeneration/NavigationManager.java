package Classes.CodeGeneration;

import java.util.*;

public class NavigationManager {
    private Map<String, String> routes;
    private String currentRoute;
    private List<NavigationListener> listeners;
    
    public interface NavigationListener {
        void onRouteChange(String oldRoute, String newRoute);
    }
    
    public NavigationManager() {
        this.routes = new HashMap<>();
        this.currentRoute = "products";
        this.listeners = new ArrayList<>();
        
        // Initialize default routes
        initializeDefaultRoutes();
    }
    
    private void initializeDefaultRoutes() {
        routes.put("products", "products-list");
        routes.put("add-product", "add-product-form");
        routes.put("product-details", "product-details");
    }
    
    public void addRoute(String route, String targetId) {
        routes.put(route, targetId);
    }
    
    public void navigateTo(String route) {
        String oldRoute = currentRoute;
        currentRoute = route;
        notifyListeners(oldRoute, route);
    }
    
    public String getCurrentRoute() {
        return currentRoute;
    }
    
    public void addListener(NavigationListener listener) {
        listeners.add(listener);
    }
    
    private void notifyListeners(String oldRoute, String newRoute) {
        for (NavigationListener listener : listeners) {
            listener.onRouteChange(oldRoute, newRoute);
        }
    }
    
    public String generateNavigationCode() {
        StringBuilder code = new StringBuilder();
        
        code.append("// Angular-like Navigation System\n");
        code.append("class NavigationManager {\n");
        code.append("    constructor() {\n");
        code.append("        this.routes = new Map();\n");
        code.append("        this.currentRoute = 'products';\n");
        code.append("        this.listeners = new Set();\n");
        code.append("        this.initializeRoutes();\n");
        code.append("    }\n\n");
        
        code.append("    initializeRoutes() {\n");
        code.append("        this.routes.set('products', 'products-list');\n");
        code.append("        this.routes.set('add-product', 'add-product-form');\n");
        code.append("        this.routes.set('product-details', 'product-details');\n");
        code.append("    }\n\n");
        
        code.append("    navigateTo(route) {\n");
        code.append("        const oldRoute = this.currentRoute;\n");
        code.append("        this.currentRoute = route;\n");
        code.append("        this.notifyListeners(oldRoute, route);\n");
        code.append("        this.updateView();\n");
        code.append("    }\n\n");
        
        code.append("    updateView() {\n");
        code.append("        // Hide all views\n");
        code.append("        const views = ['products-list', 'add-product-form', 'product-details'];\n");
        code.append("        views.forEach(viewId => {\n");
        code.append("            const element = document.getElementById(viewId);\n");
        code.append("            if (element) {\n");
        code.append("                element.style.display = 'none';\n");
        code.append("            }\n");
        code.append("        });\n\n");
        
        code.append("        // Show current view\n");
        code.append("        const currentViewId = this.routes.get(this.currentRoute);\n");
        code.append("        if (currentViewId) {\n");
        code.append("            const element = document.getElementById(currentViewId);\n");
        code.append("            if (element) {\n");
        code.append("                element.style.display = 'block';\n");
        code.append("            }\n");
        code.append("        }\n");
        code.append("    }\n\n");
        
        code.append("    addListener(listener) {\n");
        code.append("        this.listeners.add(listener);\n");
        code.append("    }\n\n");
        
        code.append("    notifyListeners(oldRoute, newRoute) {\n");
        code.append("        this.listeners.forEach(listener => {\n");
        code.append("            listener(oldRoute, newRoute);\n");
        code.append("        });\n");
        code.append("    }\n");
        code.append("}\n\n");
        
        code.append("// Global navigation manager instance\n");
        code.append("const navigationManager = new NavigationManager();\n\n");
        
        return code.toString();
    }
} 
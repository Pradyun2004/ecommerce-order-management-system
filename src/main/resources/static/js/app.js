
// ==========================================
// SHOPEASE - COMPLETE FRONTEND JAVASCRIPT
// ==========================================

const $ = id => document.getElementById(id);

const authContainer = document.querySelector(".auth-container");

const loginCard = $("loginCard");
const registerCard = $("registerCard");
const userDashboard = $("userDashboard");
const adminDashboard = $("adminDashboard");

let allProducts = [];
let currentCart = [];
let currentPaymentOrder = null;
let cartBusy = false;
let paymentBusy = false;

let adminCategories = [];
let adminProducts = [];
let adminOrders = [];
let adminPayments = [];


// ==========================================
// COMMON HELPER FUNCTIONS
// ==========================================

function createElement(tag, className = "", text) {

    const element = document.createElement(tag);

    element.className = className;

    if (text !== undefined) {
        element.textContent = text;
    }

    return element;
}

function showMessage(id, message, success = false) {

    const element = $(id);

    element.textContent = message;
    element.className = success ? "success" : "error";
}

function clearMessage(id) {
    $(id).textContent = "";
}

function formatPrice(price) {

    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(Number(price));
}

function formatDate(date) {

    if (!date) return "-";

    const value = new Date(date);

    return isNaN(value.getTime())
        ? String(date)
        : value.toLocaleString("en-IN");
}

function getUserId() {
    return Number(sessionStorage.getItem("userId"));
}

function createButton(text, className, action) {

    const button = createElement(
        "button", className, text
    );

    button.type = "button";

    button.addEventListener("click", action);

    return button;
}

function statusBadge(status) {

    return createElement(
        "span",
        "status-badge status-" +
            String(status).toLowerCase(),
        status || "UNKNOWN"
    );
}

function emptyState(message) {

    return createElement(
        "div", "empty-state", message
    );
}

function detailRow(label, value) {

    const row = createElement("div", "detail-row");

    row.append(
        createElement("span", "", label),
        createElement("strong", "", value ?? "-")
    );

    return row;
}

function tableRow(values) {

    const row = document.createElement("tr");

    values.forEach(value => {

        const cell = document.createElement("td");

        if (value instanceof Node) {
            cell.appendChild(value);
        } else {
            cell.textContent = value ?? "-";
        }

        row.appendChild(cell);
    });

    return row;
}

function emptyTable(tableId, columns) {

    const row = document.createElement("tr");
    const cell = document.createElement("td");

    cell.colSpan = columns;
    cell.textContent = "No records found";
    cell.style.textAlign = "center";

    row.appendChild(cell);

    $(tableId).replaceChildren(row);
}


// ==========================================
// API REQUEST FUNCTIONS
// ==========================================

async function getErrorMessage(response) {

    const text = await response.text();

    try {

        const data = JSON.parse(text);

        return data.message ||
            Object.values(data).join(", ");

    } catch {

        if (text.trim().startsWith("<")) {
            return "Request failed (" + response.status + ")";
        }

        return text || "Request failed (" + response.status + ")";
    }
}

async function apiRequest(url, options = {}) {

    const token = sessionStorage.getItem("token");

    if (!token) {

        logout();

        throw new Error("Please login first");
    }

    const response = await fetch(url, {

        ...options,

        headers: {
            "Content-Type": "application/json",
            ...options.headers,
            "Authorization": "Bearer " + token
        }
    });

    if (response.status === 401) {

        logout("Session expired. Please login again.");

        throw new Error("Session expired");
    }

    if (!response.ok) {

        const error = new Error(
            await getErrorMessage(response)
        );

        error.status = response.status;

        throw error;
    }

    const text = await response.text();

    if (!text.trim()) return null;

    try {
        return JSON.parse(text);
    } catch {
        return text;
    }
}


// ==========================================
// LOGIN AND REGISTRATION
// ==========================================

$("showRegister").addEventListener("click", event => {

    event.preventDefault();

    loginCard.classList.add("hidden");
    registerCard.classList.remove("hidden");

    clearMessage("registerMessage");
});

$("showLogin").addEventListener("click", event => {

    event.preventDefault();

    registerCard.classList.add("hidden");
    loginCard.classList.remove("hidden");

    clearMessage("loginMessage");
});


// Registration

$("registerForm").addEventListener("submit", async event => {

    event.preventDefault();

    const form = $("registerForm");
    const button = form.querySelector("button");

    const username = $("registerUsername").value.trim();
    const email = $("registerEmail").value.trim();
    const password = $("registerPassword").value;

    button.disabled = true;

    clearMessage("registerMessage");

    try {

        const response = await fetch("/auth/register", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                username,
                email,
                password
            })
        });

        if (!response.ok) {

            throw new Error(
                await getErrorMessage(response)
            );
        }

        form.reset();

        registerCard.classList.add("hidden");
        loginCard.classList.remove("hidden");

        showMessage(
            "loginMessage",
            "Registration successful. Please login.",
            true
        );

    } catch (error) {

        showMessage(
            "registerMessage",
            error.message,
            false
        );

    } finally {

        button.disabled = false;
    }
});


// Login

$("loginForm").addEventListener("submit", async event => {

    event.preventDefault();

    const form = $("loginForm");
    const button = form.querySelector("button");

    const username = $("loginUsername").value.trim();
    const password = $("loginPassword").value;

    button.disabled = true;

    clearMessage("loginMessage");

    try {

        const response = await fetch("/auth/login", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                username,
                password
            })
        });

        if (!response.ok) {

            throw new Error(
                await getErrorMessage(response)
            );
        }

        const data = await response.json();

        if (!data.token || !data.userId ||
            !["USER", "ADMIN"].includes(data.role)) {

            throw new Error("Invalid login response");
        }

        sessionStorage.setItem("token", data.token);
        sessionStorage.setItem("userId", data.userId);
        sessionStorage.setItem("username", data.username);
        sessionStorage.setItem("role", data.role);

        form.reset();

        if (data.role === "ADMIN") {

            openAdminDashboard();

        } else {

            openUserDashboard();
        }

    } catch (error) {

        showMessage(
            "loginMessage",
            error.message,
            false
        );

    } finally {

        button.disabled = false;
    }
});


// ==========================================
// LOGOUT
// ==========================================

function logout(message = "Logged out successfully") {

    ["token", "userId", "username", "role"]
        .forEach(key => sessionStorage.removeItem(key));

    allProducts = [];
    currentCart = [];
    currentPaymentOrder = null;

    adminCategories = [];
    adminProducts = [];
    adminOrders = [];
    adminPayments = [];

    [
        "productGrid",
        "cartItems",
        "orderItems",
        "orderDetailsInfo",
        "orderDetailsItems",
        "orderPaymentInfo",
        "orderDetailsActions",
        "adminCategoryTable",
        "adminProductTable",
        "adminOrderTable",
        "adminPaymentTable",
        "adminOrderDetailsContent"
    ].forEach(id => $(id).replaceChildren());

    userDashboard.classList.add("hidden");
    adminDashboard.classList.add("hidden");

    registerCard.classList.add("hidden");
    loginCard.classList.remove("hidden");

    authContainer.classList.remove("hidden");

    $("loginForm").reset();
    $("registerForm").reset();

    showMessage("loginMessage", message, true);
}

$("logoutBtn").addEventListener("click", () => logout());

$("adminLogoutBtn").addEventListener("click", () => logout());


// ==========================================
// USER DASHBOARD NAVIGATION
// ==========================================

function showSection(sectionId) {

    const sections = [

        "productsSection",
        "cartSection",
        "paymentSection",
        "ordersSection",
        "orderDetailsSection"
    ];

    sections.forEach(id => {

        $(id).classList.toggle(
            "hidden", id !== sectionId
        );
    });
}

function openUserDashboard() {

    authContainer.classList.add("hidden");
    adminDashboard.classList.add("hidden");

    userDashboard.classList.remove("hidden");

    $("welcomeMessage").textContent =
        "Welcome, " +
        sessionStorage.getItem("username") + "!";

    showSection("productsSection");

    loadCategories();
    loadProducts();
}

$("productsBtn").addEventListener("click", () => {

    showSection("productsSection");

    loadCategories();
    loadProducts();
});

$("cartBtn").addEventListener("click", () => {

    showSection("cartSection");

    clearMessage("cartMessage");

    loadCart();
});

$("ordersBtn").addEventListener("click", openMyOrders);


// ==========================================
// PRODUCT DASHBOARD
// ==========================================

async function loadCategories() {

    try {

        const categories =
            await apiRequest("/categories/all");

        const filter = $("categoryFilter");
        const previousValue = filter.value;

        filter.replaceChildren(
            new Option("All Categories", "all")
        );

        categories.forEach(category => {

            filter.add(
                new Option(category.name, category.id)
            );
        });

        if ([...filter.options].some(
            option => option.value === previousValue
        )) {
            filter.value = previousValue;
        }

        filterProducts();

    } catch (error) {

        showMessage(
            "productMessage", error.message, false
        );
    }
}

async function loadProducts() {

    clearMessage("productMessage");

    try {

        allProducts = await apiRequest("/products/all");

        filterProducts();

    } catch (error) {

        showMessage(
            "productMessage", error.message, false
        );
    }
}

function getProductIcon(product) {

    const name = String(product.name || "").toLowerCase();

    if (name.includes("phone") ||
        name.includes("samsung")) return "📱";

    if (name.includes("laptop")) return "💻";

    if (name.includes("headphone") ||
        name.includes("earbud")) return "🎧";

    if (name.includes("watch")) return "⌚";

    if (name.includes("shirt")) return "👕";

    if (name.includes("shoe")) return "👟";

    if (name.includes("book")) return "📚";

    return "📦";
}

function displayProducts(products) {

    const grid = $("productGrid");

    grid.replaceChildren();

    if (products.length === 0) {

        grid.appendChild(
            emptyState("No products found")
        );

        return;
    }

    products.forEach(product => {

        const card = createElement("div", "product-card");

        const image = createElement(
            "div",
            "product-image",
            getProductIcon(product)
        );

        const info = createElement("div", "product-info");

        const category = createElement(
            "p",
            "product-category",
            product.category?.name || "General"
        );

        const name = createElement(
            "h3", "", product.name
        );

        const description = createElement(
            "p",
            "product-description",
            product.description || "No description available"
        );

        const price = createElement(
            "p",
            "product-price",
            formatPrice(product.price)
        );

        const stock = createElement(
            "p",
            product.stock > 0
                ? "product-stock"
                : "product-stock out-of-stock",

            product.stock > 0
                ? "In Stock: " + product.stock
                : "Out of Stock"
        );

        const button = createButton(

            product.stock > 0
                ? "Add to Cart"
                : "Unavailable",

            "add-cart-btn",

            () => addToCart(product.id, button)
        );

        button.disabled = product.stock <= 0;

        info.append(
            category,
            name,
            description,
            price,
            stock,
            button
        );

        card.append(image, info);

        grid.appendChild(card);
    });
}

function filterProducts() {

    const search = $("productSearch")
        .value.toLowerCase().trim();

    const categoryId = $("categoryFilter").value;

    const filtered = allProducts.filter(product => {

        const matchesSearch =
            product.name.toLowerCase().includes(search);

        const matchesCategory =
            categoryId === "all" ||
            String(product.category?.id) === categoryId;

        return matchesSearch && matchesCategory;
    });

    displayProducts(filtered);
}

$("productSearch").addEventListener(
    "input", filterProducts
);

$("categoryFilter").addEventListener(
    "change", filterProducts
);


// ==========================================
// ADD TO CART
// ==========================================

async function addToCart(productId, button) {

    button.disabled = true;

    try {

        await apiRequest("/cart/add", {

            method: "POST",

            body: JSON.stringify({

                users: {
                    id: getUserId()
                },

                product: {
                    id: productId
                },

                quantity: 1
            })
        });

        showMessage(
            "productMessage",
            "Product added to cart successfully!",
            true
        );

        button.textContent = "Added!";

    } catch (error) {

        showMessage(
            "productMessage", error.message, false
        );

    } finally {

        button.disabled = false;

        setTimeout(() => {

            button.textContent = "Add to Cart";

        }, 1000);
    }
}


// ==========================================
// SHOPPING CART
// ==========================================

async function loadCart() {

    try {

        currentCart = await apiRequest(
            "/cart/user/" + getUserId()
        );

        displayCart(currentCart);

    } catch (error) {

        currentCart = [];

        displayCart(currentCart);

        showMessage(
            "cartMessage", error.message, false
        );
    }
}

function displayCart(items) {

    const container = $("cartItems");

    container.replaceChildren();

    let totalItems = 0;
    let totalAmount = 0;

    if (items.length === 0) {

        container.appendChild(
            emptyState("Your cart is empty")
        );
    }

    items.forEach(item => {

        const product = item.product;

        const subtotal =
            Number(product.price) * item.quantity;

        totalItems += item.quantity;
        totalAmount += subtotal;

        const card = createElement("div", "cart-item");

        const image = createElement(
            "div",
            "cart-item-image",
            getProductIcon(product)
        );

        const info = createElement(
            "div", "cart-item-info"
        );

        const name = createElement(
            "h3", "", product.name
        );

        const price = createElement(
            "p",
            "cart-item-price",
            formatPrice(product.price) + " per item"
        );

        const controls = createElement(
            "div", "quantity-controls"
        );

        const minusBtn = createButton(
            "-",
            "quantity-btn",
            () => updateCartQuantity(
                item.id, item.quantity - 1
            )
        );

        minusBtn.disabled =
            item.quantity <= 1 || cartBusy;

        const quantity = createElement(
            "span",
            "quantity-value",
            item.quantity
        );

        const plusBtn = createButton(
            "+",
            "quantity-btn",
            () => updateCartQuantity(
                item.id, item.quantity + 1
            )
        );

        plusBtn.disabled =
            item.quantity >= product.stock || cartBusy;

        const removeBtn = createButton(
            "Remove",
            "remove-btn",
            () => removeCartItem(item.id)
        );

        removeBtn.disabled = cartBusy;

        controls.append(
            minusBtn, quantity, plusBtn, removeBtn
        );

        info.append(name, price, controls);

        const total = createElement(
            "div",
            "cart-item-total",
            formatPrice(subtotal)
        );

        card.append(image, info, total);

        container.appendChild(card);
    });

    $("cartTotalItems").textContent = totalItems;

    $("cartSubtotal").textContent =
        formatPrice(totalAmount);

    $("cartTotalAmount").textContent =
        formatPrice(totalAmount);

    $("placeOrderBtn").disabled =
        items.length === 0 || cartBusy;

    $("clearCartBtn").disabled =
        items.length === 0 || cartBusy;
}


// Update Quantity

async function updateCartQuantity(cartId, quantity) {

    if (cartBusy || quantity < 1) return;

    cartBusy = true;

    displayCart(currentCart);

    try {

        await apiRequest(

            "/cart/update/" + cartId +
            "?quantity=" + quantity,

            { method: "PUT" }
        );

        showMessage(
            "cartMessage",
            "Quantity updated successfully",
            true
        );

        await loadCart();

    } catch (error) {

        showMessage(
            "cartMessage", error.message, false
        );

    } finally {

        cartBusy = false;

        displayCart(currentCart);
    }
}


// Remove Cart Item

async function removeCartItem(cartId) {

    if (cartBusy) return;

    cartBusy = true;

    displayCart(currentCart);

    try {

        await apiRequest(
            "/cart/remove/" + cartId,
            { method: "DELETE" }
        );

        showMessage(
            "cartMessage",
            "Product removed successfully",
            true
        );

        await loadCart();

    } catch (error) {

        showMessage(
            "cartMessage", error.message, false
        );

    } finally {

        cartBusy = false;

        displayCart(currentCart);
    }
}


// Clear Cart

async function clearCart() {

    if (cartBusy) return;

    if (!confirm("Clear all products from your cart?")) {
        return;
    }

    cartBusy = true;

    displayCart(currentCart);

    try {

        await apiRequest(
            "/cart/clear/" + getUserId(),
            { method: "DELETE" }
        );

        showMessage(
            "cartMessage",
            "Cart cleared successfully",
            true
        );

        await loadCart();

    } catch (error) {

        showMessage(
            "cartMessage", error.message, false
        );

    } finally {

        cartBusy = false;

        displayCart(currentCart);
    }
}

$("clearCartBtn").addEventListener("click", clearCart);


// ==========================================
// ORDER PLACEMENT
// ==========================================

async function placeOrder() {

    if (cartBusy || currentCart.length === 0) return;

    if (!confirm("Do you want to place this order?")) {
        return;
    }

    cartBusy = true;

    displayCart(currentCart);

    try {

        const order = await apiRequest(

            "/orders/place/" + getUserId(),

            { method: "POST" }
        );

        currentCart = [];

        displayCart(currentCart);

        openPayment(order);

    } catch (error) {

        showMessage(
            "cartMessage", error.message, false
        );

    } finally {

        cartBusy = false;

        displayCart(currentCart);
    }
}

$("placeOrderBtn").addEventListener(
    "click", placeOrder
);


// ==========================================
// PAYMENT
// ==========================================

function openPayment(order) {

    currentPaymentOrder = order;

    clearMessage("paymentMessage");

    $("paymentOrderId").textContent = "#" + order.id;

    $("paymentAmount").textContent =
        formatPrice(order.totalAmount);

    document.querySelector(
        'input[name="paymentMethod"][value="COD"]'
    ).checked = true;

    updatePaymentMethod();

    $("confirmPaymentBtn").disabled = paymentBusy;

    showSection("paymentSection");
}

function updatePaymentMethod() {

    const method = document.querySelector(
        'input[name="paymentMethod"]:checked'
    ).value;

    $("qrPaymentBox").classList.toggle(
        "hidden", method !== "ONLINE"
    );

    $("confirmPaymentBtn").textContent =
        method === "ONLINE"
            ? "Simulate Payment"
            : "Confirm Cash on Delivery";
}

document.querySelectorAll(
    'input[name="paymentMethod"]'
).forEach(input => {

    input.addEventListener(
        "change", updatePaymentMethod
    );
});

async function confirmPayment() {

    if (!currentPaymentOrder || paymentBusy) return;

    const order = currentPaymentOrder;

    const method = document.querySelector(
        'input[name="paymentMethod"]:checked'
    ).value;

    paymentBusy = true;

    $("confirmPaymentBtn").disabled = true;

    document.querySelectorAll(
        'input[name="paymentMethod"]'
    ).forEach(input => input.disabled = true);

    try {

        const payment = await apiRequest(

            "/payments/make/" + order.id +
            "?paymentMethod=" + encodeURIComponent(method),

            { method: "POST" }
        );

        currentPaymentOrder = null;

        await openMyOrders();

        showMessage(

            "ordersMessage",

            method === "COD"
                ? "Order confirmed with Cash on Delivery."
                : "Demo payment successful! No money transferred.",

            true
        );

    } catch (error) {

        showMessage(
            "paymentMessage", error.message, false
        );

    } finally {

        paymentBusy = false;

        $("confirmPaymentBtn").disabled =
            currentPaymentOrder === null;

        document.querySelectorAll(
            'input[name="paymentMethod"]'
        ).forEach(input => input.disabled = false);
    }
}

$("confirmPaymentBtn").addEventListener(
    "click", confirmPayment
);

$("backToOrdersBtn").addEventListener(
    "click", openMyOrders
);


// ==========================================
// MY ORDERS
// ==========================================

async function openMyOrders() {

    showSection("ordersSection");

    clearMessage("ordersMessage");

    await loadOrders();
}

async function loadOrders() {

    const container = $("orderItems");

    container.replaceChildren();

    try {

        const orders = await apiRequest(
            "/orders/user/" + getUserId()
        );

        if (orders.length === 0) {

            container.appendChild(
                emptyState("You have not placed any orders")
            );

            return;
        }

        orders.sort((a, b) => b.id - a.id);

        orders.forEach(order => {

            const card = createElement(
                "div", "order-card"
            );

            const header = createElement(
                "div", "order-header"
            );

            const heading = createElement("div");

            heading.append(

                createElement(
                    "h3", "", "Order #" + order.id
                ),

                createElement(
                    "p",
                    "order-date",
                    formatDate(order.orderDate)
                )
            );

            header.append(
                heading,
                statusBadge(order.status)
            );

            const amount = createElement(
                "p",
                "order-amount",
                formatPrice(order.totalAmount)
            );

            const actions = createElement(
                "div", "order-actions"
            );

            actions.appendChild(

                createButton(
                    "View Details",
                    "",
                    () => openOrderDetails(order.id)
                )
            );

            card.append(header, amount, actions);

            container.appendChild(card);
        });

    } catch (error) {

        showMessage(
            "ordersMessage", error.message, false
        );
    }
}

$("refreshOrdersBtn").addEventListener(
    "click", loadOrders
);

$("backToMyOrdersBtn").addEventListener(
    "click", openMyOrders
);


// ==========================================
// GET PAYMENT BY ORDER
// ==========================================

async function getOrderPayment(orderId) {

    try {

        return await apiRequest(
            "/payments/order/" + orderId
        ) || null;

    } catch (error) {

        if (error.status === 404) return null;

        throw error;
    }
}


// ==========================================
// ORDER DETAILS
// ==========================================

async function openOrderDetails(orderId) {

    showSection("orderDetailsSection");

    clearMessage("orderDetailsMessage");

    $("orderDetailsInfo").replaceChildren();
    $("orderDetailsItems").replaceChildren();
    $("orderPaymentInfo").replaceChildren();
    $("orderDetailsActions").replaceChildren();

    try {

        const [order, items, payment] = await Promise.all([

            apiRequest("/orders/" + orderId),

            apiRequest("/orders/items/" + orderId),

            getOrderPayment(orderId)
        ]);

        if (!order) {
            throw new Error("Order not found");
        }

        $("orderDetailsInfo").append(

            detailRow("Order ID", "#" + order.id),

            detailRow(
                "Order Date",
                formatDate(order.orderDate)
            ),

            detailRow("Status", order.status),

            detailRow(
                "Total Amount",
                formatPrice(order.totalAmount)
            )
        );

        items.forEach(item => {

            const card = createElement(
                "div", "order-detail-item"
            );

            const image = createElement(
                "div",
                "cart-item-image",
                getProductIcon(item.product)
            );

            const info = createElement(
                "div", "cart-item-info"
            );

            info.append(

                createElement(
                    "h3", "", item.product.name
                ),

                createElement(
                    "p", "",
                    "Quantity: " + item.quantity
                ),

                createElement(
                    "p", "",
                    "Unit Price: " + formatPrice(item.price)
                )
            );

            const total = createElement(
                "strong",
                "cart-item-total",
                formatPrice(item.price * item.quantity)
            );

            card.append(image, info, total);

            $("orderDetailsItems").appendChild(card);
        });

        displayPaymentInfo(
            $("orderPaymentInfo"), payment
        );

        const actions = $("orderDetailsActions");

        if (order.status === "PLACED") {

            if (!payment) {

                actions.appendChild(

                    createButton(
                        "Complete Payment",
                        "",
                        () => openPayment(order)
                    )
                );
            }

            if (!payment ||
                payment.paymentStatus !== "SUCCESS") {

                actions.appendChild(

                    createButton(
                        "Cancel Order",
                        "cancel-btn",
                        () => cancelOrder(order.id)
                    )
                );

            } else {

                actions.appendChild(

                    createElement(
                        "p",
                        "warning",
                        "Paid orders require refund processing."
                    )
                );
            }
        }

    } catch (error) {

        showMessage(
            "orderDetailsMessage",
            error.message,
            false
        );
    }
}

function displayPaymentInfo(container, payment) {

    container.replaceChildren();

    if (!payment) {

        container.appendChild(

            createElement(
                "p", "", "Payment method not selected"
            )
        );

        return;
    }

    container.append(

        detailRow(
            "Payment ID", payment.id
        ),

        detailRow(
            "Payment Method", payment.paymentMethod
        ),

        detailRow(
            "Payment Status", payment.paymentStatus
        ),

        detailRow(
            "Amount", formatPrice(payment.amount)
        ),

        detailRow(
            "Transaction ID", payment.transactionId || "-"
        ),

        detailRow(
            "Payment Date", formatDate(payment.paymentDate)
        )
    );

    if (payment.paymentMethod === "ONLINE") {

        container.appendChild(

            createElement(
                "p",
                "warning",
                "Simulated payment - no real transaction."
            )
        );
    }
}


// ==========================================
// CANCEL ORDER
// ==========================================

async function cancelOrder(orderId) {

    if (!confirm("Are you sure you want to cancel this order?")) {
        return;
    }

    const buttons = $("orderDetailsActions")
        .querySelectorAll("button");

    buttons.forEach(button => button.disabled = true);

    try {

        await apiRequest(

            "/orders/cancel/" + orderId,

            { method: "PUT" }
        );

        await openOrderDetails(orderId);

        showMessage(
            "orderDetailsMessage",
            "Order cancelled successfully",
            true
        );

    } catch (error) {

        showMessage(
            "orderDetailsMessage",
            error.message,
            false
        );

    } finally {

        buttons.forEach(button => button.disabled = false);
    }
}


// ==========================================
// ADMIN DASHBOARD
// ==========================================

function showAdminSection(sectionId) {

    const sections = [

        "adminHomeSection",
        "adminCategoriesSection",
        "adminProductsSection",
        "adminOrdersSection",
        "adminPaymentsSection"
    ];

    sections.forEach(id => {

        $(id).classList.toggle(
            "hidden", id !== sectionId
        );
    });
}

function openAdminDashboard() {

    authContainer.classList.add("hidden");
    userDashboard.classList.add("hidden");

    adminDashboard.classList.remove("hidden");

    $("adminWelcomeMessage").textContent =
        "Welcome, " +
        sessionStorage.getItem("username") + "!";

    showAdminSection("adminHomeSection");

    loadAdminHome();
}


// Admin Navigation

$("adminHomeBtn").addEventListener("click", () => {

    showAdminSection("adminHomeSection");

    loadAdminHome();
});

$("adminCategoriesBtn").addEventListener("click", () => {

    showAdminSection("adminCategoriesSection");

    resetCategoryForm();

    loadAdminCategories();
});

$("adminProductsBtn").addEventListener("click", () => {

    showAdminSection("adminProductsSection");

    resetProductForm();

    loadAdminProducts();
});

$("adminOrdersBtn").addEventListener("click", () => {

    showAdminSection("adminOrdersSection");

    loadAdminOrders();
});

$("adminPaymentsBtn").addEventListener("click", () => {

    showAdminSection("adminPaymentsSection");

    loadAdminPayments();
});


// ==========================================
// ADMIN DASHBOARD STATISTICS
// ==========================================

async function loadAdminHome() {

    clearMessage("adminHomeMessage");

    try {

        const [categories, products, orders, payments] =
            await Promise.all([

                apiRequest("/categories/all"),

                apiRequest("/products/all"),

                apiRequest("/orders/all"),

                apiRequest("/payments/all")
            ]);

        $("totalCategories").textContent =
            categories.length;

        $("totalProducts").textContent =
            products.length;

        $("totalOrders").textContent =
            orders.length;

        $("totalPayments").textContent =
            payments.length;

        const revenue = payments

            .filter(payment =>
                payment.paymentStatus === "SUCCESS"
            )

            .reduce((total, payment) =>

                total + Number(payment.amount), 0
            );

        $("totalRevenue").textContent =
            formatPrice(revenue);

        $("pendingOrders").textContent =

            orders.filter(order =>

                order.status === "PLACED" ||
                order.status === "SHIPPED"

            ).length;

    } catch (error) {

        showMessage(
            "adminHomeMessage",
            error.message,
            false
        );
    }
}


// ==========================================
// ADMIN CATEGORY MANAGEMENT
// ==========================================

async function loadAdminCategories() {

    try {

        adminCategories = await apiRequest(
            "/categories/all"
        );

        displayAdminCategories();

    } catch (error) {

        showMessage(
            "adminCategoryMessage",
            error.message,
            false
        );
    }
}

function displayAdminCategories() {

    const table = $("adminCategoryTable");

    table.replaceChildren();

    if (adminCategories.length === 0) {

        emptyTable("adminCategoryTable", 4);

        return;
    }

    adminCategories.forEach(category => {

        const actions = createElement(
            "div", "table-actions"
        );

        actions.append(

            createButton(
                "Edit",
                "edit-btn",
                () => editCategory(category)
            ),

            createButton(
                "Delete",
                "delete-btn",
                () => deleteCategory(category.id)
            )
        );

        table.appendChild(

            tableRow([

                category.id,
                category.name,
                category.description || "-",
                actions
            ])
        );
    });
}

function editCategory(category) {

    $("categoryId").value = category.id;

    $("categoryName").value = category.name;

    $("categoryDescription").value =
        category.description || "";

    $("categoryFormTitle").textContent =
        "Edit Category";

    $("saveCategoryBtn").textContent =
        "Update Category";

    $("cancelCategoryEditBtn")
        .classList.remove("hidden");

    $("categoryForm").scrollIntoView({
        behavior: "smooth"
    });
}

function resetCategoryForm() {

    $("categoryForm").reset();

    $("categoryId").value = "";

    $("categoryFormTitle").textContent =
        "Add Category";

    $("saveCategoryBtn").textContent =
        "Add Category";

    $("cancelCategoryEditBtn")
        .classList.add("hidden");
}

$("cancelCategoryEditBtn").addEventListener(
    "click", resetCategoryForm
);


// Add or Update Category

$("categoryForm").addEventListener(
    "submit", async event => {

        event.preventDefault();

        const id = $("categoryId").value;

        const button = $("saveCategoryBtn");

        const category = {

            name: $("categoryName").value.trim(),

            description:
                $("categoryDescription").value.trim()
        };

        if (!category.name) {

            showMessage(
                "adminCategoryMessage",
                "Category name is required",
                false
            );

            return;
        }

        button.disabled = true;

        try {

            const url = id
                ? "/categories/update/" + id
                : "/categories/add";

            await apiRequest(url, {

                method: id ? "PUT" : "POST",

                body: JSON.stringify(category)
            });

            showMessage(

                "adminCategoryMessage",

                id
                    ? "Category updated successfully"
                    : "Category added successfully",

                true
            );

            resetCategoryForm();

            await loadAdminCategories();

        } catch (error) {

            showMessage(
                "adminCategoryMessage",
                error.message,
                false
            );

        } finally {

            button.disabled = false;
        }
    }
);


// Delete Category

async function deleteCategory(id) {

    if (!confirm("Delete this category?")) return;

    try {

        await apiRequest(

            "/categories/delete/" + id,

            { method: "DELETE" }
        );

        resetCategoryForm();

        showMessage(
            "adminCategoryMessage",
            "Category deleted successfully",
            true
        );

        await loadAdminCategories();

    } catch (error) {

        showMessage(
            "adminCategoryMessage",
            error.message,
            false
        );
    }
}


// ==========================================
// ADMIN PRODUCT MANAGEMENT
// ==========================================

async function loadAdminProducts() {

    try {

        const [categories, products] =
            await Promise.all([

                apiRequest("/categories/all"),

                apiRequest("/products/all")
            ]);

        adminCategories = categories;
        adminProducts = products;

        populateProductCategories();

        displayAdminProducts();

    } catch (error) {

        showMessage(
            "adminProductMessage",
            error.message,
            false
        );
    }
}

function populateProductCategories() {

    const select = $("productCategory");

    const previousValue = select.value;

    select.replaceChildren(
        new Option("Select Category", "")
    );

    adminCategories.forEach(category => {

        select.add(
            new Option(category.name, category.id)
        );
    });

    if ([...select.options].some(
        option => option.value === previousValue
    )) {
        select.value = previousValue;
    }
}

function displayAdminProducts() {

    const table = $("adminProductTable");

    table.replaceChildren();

    if (adminProducts.length === 0) {

        emptyTable("adminProductTable", 6);

        return;
    }

    adminProducts.forEach(product => {

        const actions = createElement(
            "div", "table-actions"
        );

        actions.append(

            createButton(
                "Edit",
                "edit-btn",
                () => editProduct(product)
            ),

            createButton(
                "Delete",
                "delete-btn",
                () => deleteProduct(product.id)
            )
        );

        table.appendChild(

            tableRow([

                product.id,

                product.name,

                product.category?.name || "-",

                formatPrice(product.price),

                product.stock,

                actions
            ])
        );
    });
}

function editProduct(product) {

    $("productId").value = product.id;

    $("productName").value = product.name;

    $("productDescription").value =
        product.description || "";

    $("productPrice").value = product.price;

    $("productStock").value = product.stock;

    $("productCategory").value =
        product.category?.id || "";

    $("productFormTitle").textContent =
        "Edit Product";

    $("saveProductBtn").textContent =
        "Update Product";

    $("cancelProductEditBtn")
        .classList.remove("hidden");

    $("productForm").scrollIntoView({
        behavior: "smooth"
    });
}

function resetProductForm() {

    $("productForm").reset();

    $("productId").value = "";

    $("productFormTitle").textContent =
        "Add Product";

    $("saveProductBtn").textContent =
        "Add Product";

    $("cancelProductEditBtn")
        .classList.add("hidden");
}

$("cancelProductEditBtn").addEventListener(
    "click", resetProductForm
);


// Add or Update Product

$("productForm").addEventListener(
    "submit", async event => {

        event.preventDefault();

        const id = $("productId").value;

        const button = $("saveProductBtn");

        const product = {

            name: $("productName").value.trim(),

            description:
                $("productDescription").value.trim(),

            price: Number($("productPrice").value),

            stock: Number($("productStock").value),

            category: {

                id: Number($("productCategory").value)
            }
        };

        if (!product.name ||
            !Number.isFinite(product.price) ||
            product.price <= 0 ||
            !Number.isInteger(product.stock) ||
            product.stock < 0 ||
            !product.category.id) {

            showMessage(
                "adminProductMessage",
                "Please enter valid product details",
                false
            );

            return;
        }

        button.disabled = true;

        try {

            const url = id
                ? "/products/update/" + id
                : "/products/add";

            await apiRequest(url, {

                method: id ? "PUT" : "POST",

                body: JSON.stringify(product)
            });

            showMessage(

                "adminProductMessage",

                id
                    ? "Product updated successfully"
                    : "Product added successfully",

                true
            );

            resetProductForm();

            await loadAdminProducts();

        } catch (error) {

            showMessage(
                "adminProductMessage",
                error.message,
                false
            );

        } finally {

            button.disabled = false;
        }
    }
);


// Delete Product

async function deleteProduct(id) {

    if (!confirm("Delete this product?")) return;

    try {

        await apiRequest(

            "/products/delete/" + id,

            { method: "DELETE" }
        );

        resetProductForm();

        showMessage(
            "adminProductMessage",
            "Product deleted successfully",
            true
        );

        await loadAdminProducts();

    } catch (error) {

        showMessage(
            "adminProductMessage",
            error.message,
            false
        );
    }
}


// ==========================================
// ADMIN ORDER MANAGEMENT
// ==========================================

async function loadAdminOrders() {

    try {

        adminOrders = await apiRequest("/orders/all");

        adminOrders.sort((a, b) => b.id - a.id);

        displayAdminOrders();

    } catch (error) {

        showMessage(
            "adminOrderMessage",
            error.message,
            false
        );
    }
}

function displayAdminOrders() {

    const table = $("adminOrderTable");

    table.replaceChildren();

    const filter = $("adminOrderFilter").value;

    const orders = adminOrders.filter(order =>

        filter === "all" || order.status === filter
    );

    if (orders.length === 0) {

        emptyTable("adminOrderTable", 6);

        return;
    }

    orders.forEach(order => {

        const actions = createElement(
            "div", "table-actions"
        );

        actions.appendChild(

            createButton(
                "Details",
                "secondary-btn",
                () => viewAdminOrderDetails(order.id)
            )
        );

        if (order.status === "PLACED") {

            actions.appendChild(

                createButton(
                    "Ship",
                    "",
                    event => updateOrderStatus(
                        order.id,
                        "SHIPPED",
                        event.currentTarget
                    )
                )
            );
        }

        if (order.status === "SHIPPED") {

            actions.appendChild(

                createButton(
                    "Deliver",
                    "success-btn",
                    event => updateOrderStatus(
                        order.id,
                        "DELIVERED",
                        event.currentTarget
                    )
                )
            );
        }

        table.appendChild(

            tableRow([

                "#" + order.id,

                order.users?.username || "-",

                formatPrice(order.totalAmount),

                formatDate(order.orderDate),

                statusBadge(order.status),

                actions
            ])
        );
    });
}

$("adminOrderFilter").addEventListener(
    "change", displayAdminOrders
);

$("refreshAdminOrdersBtn").addEventListener(
    "click", loadAdminOrders
);


// Update Order Status

async function updateOrderStatus(id, status, button) {

    if (!confirm("Update order status to " + status + "?")) {
        return;
    }

    button.disabled = true;

    try {

        await apiRequest(

            "/orders/status/" + id +
            "?status=" + encodeURIComponent(status),

            { method: "PUT" }
        );

        showMessage(
            "adminOrderMessage",
            "Order status updated to " + status,
            true
        );

        $("adminOrderDetails").classList.add("hidden");

        await loadAdminOrders();

    } catch (error) {

        showMessage(
            "adminOrderMessage",
            error.message,
            false
        );

    } finally {

        button.disabled = false;
    }
}


// Admin Order Details

async function viewAdminOrderDetails(orderId) {

    const panel = $("adminOrderDetails");

    const container = $("adminOrderDetailsContent");

    container.replaceChildren();

    try {

        const [order, items, payment] =
            await Promise.all([

                apiRequest("/orders/" + orderId),

                apiRequest("/orders/items/" + orderId),

                getOrderPayment(orderId)
            ]);

        if (!order) {
            throw new Error("Order not found");
        }

        container.append(

            detailRow(
                "Order ID", "#" + order.id
            ),

            detailRow(
                "Customer", order.users?.username
            ),

            detailRow(
                "Email", order.users?.email
            ),

            detailRow(
                "Order Date", formatDate(order.orderDate)
            ),

            detailRow(
                "Order Status", order.status
            ),

            detailRow(
                "Total Amount",
                formatPrice(order.totalAmount)
            ),

            createElement("hr"),

            createElement("h3", "", "Ordered Products")
        );

        items.forEach(item => {

            container.appendChild(

                detailRow(

                    item.product.name +
                        " × " + item.quantity,

                    formatPrice(
                        item.price * item.quantity
                    )
                )
            );
        });

        container.append(

            createElement("hr"),

            createElement("h3", "", "Payment Information")
        );

        const paymentContainer = createElement("div");

        displayPaymentInfo(paymentContainer, payment);

        container.appendChild(paymentContainer);

        panel.classList.remove("hidden");

        panel.scrollIntoView({
            behavior: "smooth"
        });

    } catch (error) {

        showMessage(
            "adminOrderMessage",
            error.message,
            false
        );
    }
}

$("closeAdminOrderDetailsBtn").addEventListener(
    "click", () => {

        $("adminOrderDetails").classList.add("hidden");
    }
);


// ==========================================
// ADMIN PAYMENT MANAGEMENT
// ==========================================

async function loadAdminPayments() {

    try {

        adminPayments = await apiRequest(
            "/payments/all"
        );

        adminPayments.sort((a, b) => b.id - a.id);

        displayAdminPayments();

    } catch (error) {

        showMessage(
            "adminPaymentMessage",
            error.message,
            false
        );
    }
}

function displayAdminPayments() {

    const table = $("adminPaymentTable");

    table.replaceChildren();

    const filter = $("adminPaymentFilter").value;

    const payments = adminPayments.filter(payment =>

        filter === "all" ||
        payment.paymentStatus === filter
    );

    if (payments.length === 0) {

        emptyTable("adminPaymentTable", 8);

        return;
    }

    payments.forEach(payment => {

        const actions = createElement(
            "div", "table-actions"
        );

        if (payment.paymentMethod === "COD" &&
            payment.paymentStatus === "PENDING" &&
            payment.orders?.status === "DELIVERED") {

            actions.appendChild(

                createButton(

                    "Mark Paid",

                    "success-btn",

                    event => updatePaymentStatus(
                        payment.id,
                        event.currentTarget
                    )
                )
            );

        } else {

            actions.textContent = "-";
        }

        const transactionId = createElement(
            "span",
            "transaction-id",
            payment.transactionId || "-"
        );

        table.appendChild(

            tableRow([

                payment.id,

                "#" + (payment.orders?.id ?? "-"),

                formatPrice(payment.amount),

                payment.paymentMethod,

                statusBadge(payment.paymentStatus),

                transactionId,

                formatDate(payment.paymentDate),

                actions
            ])
        );
    });
}

$("adminPaymentFilter").addEventListener(
    "change", displayAdminPayments
);

$("refreshAdminPaymentsBtn").addEventListener(
    "click", loadAdminPayments
);


// Update COD Payment Status

async function updatePaymentStatus(id, button) {

    if (!confirm("Confirm that COD payment was received?")) {
        return;
    }

    button.disabled = true;

    try {

        await apiRequest(

            "/payments/status/" + id +
            "?status=SUCCESS",

            { method: "PUT" }
        );

        showMessage(
            "adminPaymentMessage",
            "Payment marked as successful",
            true
        );

        await loadAdminPayments();

    } catch (error) {

        showMessage(
            "adminPaymentMessage",
            error.message,
            false
        );

    } finally {

        button.disabled = false;
    }
}


// ==========================================
// RESTORE SESSION AFTER PAGE REFRESH
// ==========================================

function restoreSession() {

    const token = sessionStorage.getItem("token");

    const role = sessionStorage.getItem("role");

    if (!token) return;

    if (role === "ADMIN") {

        openAdminDashboard();

    } else if (role === "USER") {

        openUserDashboard();

    } else {

        logout("Please login again");
    }
}

restoreSession();


// ==========================================
// END OF SHOPEASE FRONTEND
// ==========================================

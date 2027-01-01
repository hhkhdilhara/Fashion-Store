
let cart = [];

// Load products from Spring Boot API
async function loadProducts() {
    const container = document.getElementById("product-container");

    try {
        const response = await fetch("http://localhost:8081/api/products");

        if (!response.ok) {
            throw new Error("Could not load products");
        }

        const products = await response.json();

        container.innerHTML = "";

        products.forEach((product) => {
            const card = document.createElement("div");
            card.className = "product-card";

            const imageClass = {
                1: "image-one",
                2: "image-two",
                3: "image-three",
                4: "image-four"
            }[product.product_id] || "image-one";

            card.innerHTML = `
                <div class="product-image ${imageClass}"></div>
                <h3>${product.name}</h3>
                <p>Rs. ${Number(product.price).toFixed(2)}</p>
                <p>Category: ${product.category}</p>
                <p>Size: ${product.size}</p>
                <p>Stock: ${product.stock}</p>
                <button ${product.stock <= 0 ? "disabled" : ""}>
                    ${product.stock <= 0 ? "Out of Stock" : "Add to Cart"}
                </button>
            `;

            const button = card.querySelector("button");

            button.addEventListener("click", () => {
                cart.push({
                    id: product.product_id,
                    name: product.name,
                    price: Number(product.price)
                });

                updateCart();
                alert(product.name + " added to your cart!");
            });

            container.appendChild(card);
        });

    } catch (error) {
        container.innerHTML = "<p>Unable to load products. Please check the API connection.</p>";
        console.error(error);
    }
}

// Update shopping cart
function updateCart() {
    const cartItems = document.getElementById("cart-items");
    const cartCount = document.getElementById("cart-count");
    const cartTotal = document.getElementById("cart-total");

    cartItems.innerHTML = "";

    let total = 0;

    cart.forEach((item, index) => {
        total += item.price;

        cartItems.innerHTML += `
            <p>
                ${item.name} - Rs. ${item.price.toFixed(2)}
                <button onclick="removeItem(${index})">Remove</button>
            </p>
        `;
    });

    if (cart.length === 0) {
        cartItems.textContent = "Your cart is empty.";
    }

    cartCount.textContent = cart.length;
    cartTotal.textContent = "Total: Rs. " + total.toFixed(2);
}

function removeItem(index) {
    cart.splice(index, 1);
    updateCart();
}

function showCart() {
    document.getElementById("cart-section").scrollIntoView({
        behavior: "smooth"
    });
}

function searchProducts() {
    const searchValue = document.getElementById("product-search")
        .value.toLowerCase();

    const products = document.querySelectorAll(".product-card");

    products.forEach((product) => {
        const productName = product.querySelector("h3")
            .textContent.toLowerCase();

        product.style.display = productName.includes(searchValue)
            ? "block"
            : "none";
    });
}


// Checkout function
async function checkout() {

    const customerName = document
        .getElementById("customer-name")
        .value.trim();

    const message = document.getElementById("checkout-message");

    // Check customer name
    if (customerName === "") {
        message.textContent = "Please enter your name.";
        return;
    }

    // Check cart
    if (cart.length === 0) {
        message.textContent = "Your cart is empty.";
        return;
    }

    // Prepare order data
    const order = {
        customerName: customerName,
        items: cart.map(item => ({
            productId: item.id,
            quantity: 1
        }))
    };

    try {

        const response = await fetch("http://localhost:8081/api/sales", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(order)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Order failed");
        }

        message.textContent =
            "Order placed successfully! Total: Rs. " +
            Number(result.total).toFixed(2);

        // Clear cart after successful order
        cart = [];
        updateCart();

        document.getElementById("customer-name").value = "";

        // Reload products to update stock
        loadProducts();

    } catch (error) {

        message.textContent = error.message;
        console.error("Checkout error:", error);

    }
}

// Load customer order history
async function loadOrderHistory() {

    const customerName = document
        .getElementById("order-customer-name")
        .value.trim();

    const historyDiv = document.getElementById("order-history");

    if (customerName === "") {
        historyDiv.textContent = "Please enter your name.";
        return;
    }

    historyDiv.textContent = "Loading orders...";

    try {
        const response = await fetch(
            "http://localhost:8081/api/sales/history"
        );

        if (!response.ok) {
            throw new Error("Unable to load order history");
        }

        const orders = await response.json();

        const customerOrders = orders.filter(order =>
            order.customer_name.toLowerCase() ===
            customerName.toLowerCase()
        );

        historyDiv.innerHTML = "";

        if (customerOrders.length === 0) {
            historyDiv.textContent = "No orders found.";
            return;
        }

        customerOrders.forEach(order => {

            historyDiv.innerHTML += `
                <div class="order-card">
                    <h3>Order #${order.sale_id}</h3>
                    <p>Product: ${order.product_name}</p>
                    <p>Quantity: ${order.quantity}</p>
                    <p>Total: Rs. ${Number(order.total).toFixed(2)}</p>
                    <p>Date: ${order.sale_date}</p>
                </div>
            `;

        });

    } catch (error) {
        historyDiv.textContent = error.message;
        console.error(error);
    }
}


// Load products when website opens
loadProducts();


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

            const card = document.createElement("div");
            card.className = "order-card";

            card.innerHTML = `
                <h3>Order #${order.sale_id}</h3>
                <p>Product: ${order.product_name}</p>
                <p>Quantity: ${order.quantity}</p>
                <p>Total: Rs. ${Number(order.total).toFixed(2)}</p>
                <p>Date: ${order.sale_date}</p>
            `;

            historyDiv.appendChild(card);
        });

    } catch (error) {
        historyDiv.textContent = error.message;
        console.error("Order history error:", error);
    }
}

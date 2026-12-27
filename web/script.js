
let cart = [];

const buttons = document.querySelectorAll(".product-card button");

buttons.forEach((button) => {
    button.addEventListener("click", function () {

        const productCard = button.parentElement;

        const productName = productCard.querySelector("h3").textContent;
        const productPrice = productCard.querySelector("p").textContent;

        const price = Number(productPrice.replace(/[^0-9.]/g, ""));

        cart.push({
            name: productName,
            price: price
        });

        updateCart();

        alert(productName + " added to your cart!");
    });
});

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
    const searchValue = document
        .getElementById("product-search")
        .value.toLowerCase();

    const products = document.querySelectorAll(".product-card");

    products.forEach((product) => {
        const productName = product
            .querySelector("h3")
            .textContent.toLowerCase();

        if (productName.includes(searchValue)) {
            product.style.display = "block";
        } else {
            product.style.display = "none";
        }
    });
}

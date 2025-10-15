const LOGIN_URL = "http://localhost:8080/api/auth/login";

document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;
    const msg = document.getElementById("loginMsg");

    try {
        const response = await fetch(LOGIN_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            msg.textContent = "Credenciales inválidas";
            msg.style.color = "red";
            return;
        }

        const data = await response.json();
        localStorage.setItem("token", data.token);
        localStorage.setItem("username", data.username);

        msg.textContent = "Login exitoso. Redirigiendo...";
        msg.style.color = "#ff4d94";

        setTimeout(() => {
            window.location.href = "index.html";
        }, 1000);

    } catch (err) {
        console.error(err);
        msg.textContent = "Error de conexión con el servidor";
        msg.style.color = "red";
    }
});
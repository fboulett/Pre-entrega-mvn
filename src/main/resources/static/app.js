const API = "/api";
const cartKey = "tienda-apex-cart";
const productGrid = document.querySelector("#product-grid");
const adminProductList = document.querySelector("#admin-product-list");
const productFormPanel = document.querySelector("#product-form-panel");
const productForm = document.querySelector("#product-form");
let products = [];
let categories = [];
let users = [];
let cart = loadSavedCart();
let checkoutUserId = null;
let pendingDeleteId = null;
let pendingDeleteName = "";

async function apiRequest(path, options = {}) {
	const response = await fetch(path, options);
	let data = null;
	if (response.status !== 204) {
		data = await response.json().catch(() => null);
	}
	if (!response.ok) {
		throw new Error(data?.message || data?.error || "No se pudo completar la solicitud.");
	}
	return data;
}

function loadSavedCart() {
	try {
		const saved = JSON.parse(localStorage.getItem(cartKey) || "[]");
		return Array.isArray(saved) ? saved : [];
	} catch {
		return [];
	}
}

function escapeHtml(value) {
	return String(value ?? "")
		.replaceAll("&", "&amp;")
		.replaceAll("<", "&lt;")
		.replaceAll(">", "&gt;")
		.replaceAll('"', "&quot;")
		.replaceAll("'", "&#39;");
}

function money(value) {
	return `$${Number(value || 0).toLocaleString("es-AR")}`;
}

function showToast(message, isError = false) {
	const toast = document.querySelector("#toast");
	toast.textContent = message;
	toast.className = `toast${isError ? " error" : ""}`;
	toast.hidden = false;
	window.clearTimeout(showToast.timeoutId);
	showToast.timeoutId = window.setTimeout(() => { toast.hidden = true; }, 3500);
}

function showView(view) {
	const section = view === "administracion" ? "administracion" : view === "carrito" ? "carrito" : "productos";
	document.querySelectorAll(".page-section").forEach(item => item.classList.toggle("active", item.id === section));
	document.querySelectorAll(".nav-link").forEach(item => item.classList.toggle("active", item.dataset.view === section));
	if (section === "administracion") {
		loadAdminData();
	}
	if (view === "catalogo") {
		document.querySelector("#catalogo").scrollIntoView({ behavior: "smooth" });
	} else {
		window.scrollTo({ top: 0, behavior: "smooth" });
	}
}

function saveCart() {
	localStorage.setItem(cartKey, JSON.stringify(cart));
	renderCart();
}

function syncCartWithProducts() {
	cart = cart.map(item => {
		const product = products.find(candidate => candidate.id === item.productoId);
		return product
			? { ...item, nombre: product.nombre, precio: product.precio, imagen: product.imagen || "" }
			: item;
	});
	saveCart();
}

async function loadProducts(nombre = "") {
	try {
		const path = nombre
			? `${API}/productos?nombre=${encodeURIComponent(nombre)}`
			: `${API}/productos`;
		products = await apiRequest(path);
		renderProducts();
		renderAdminProducts();
		syncCartWithProducts();
	} catch (error) {
		showToast(error.message, true);
	}
}

function renderProducts() {
	const categoryId = document.querySelector("#catalog-category").value;
	const visible = products.filter(product =>
		!categoryId || String(product.categoria?.id || "") === categoryId
	);
	document.querySelector("#product-result-count").textContent =
		`${visible.length} ${visible.length === 1 ? "producto" : "productos"}`;
	productGrid.innerHTML = visible.length
		? visible.map(productCard).join("")
		: `<div class="empty-state">No encontramos productos con esos filtros.</div>`;
	attachImageFallbacks(productGrid);
}

function productCard(product) {
	const stock = Number(product.stock);
	const lowStock = stock > 0 && stock <= 5;
	const category = product.categoria?.nombre || "Tecnología";
	return `
		<article class="product-card">
			<div class="product-image-wrap">
				<img src="${escapeHtml(product.imagen || fallbackImage)}" alt="${escapeHtml(product.nombre)}">
				<span class="product-category">${escapeHtml(category)}</span>
			</div>
			<div class="product-card-body">
				<h3>${escapeHtml(product.nombre)}</h3>
				<p>${escapeHtml(product.descripcion || "Tecnología para acompañar tus ideas.")}</p>
				<div class="product-card-bottom">
					<span class="product-price">${money(product.precio)}</span>
					<span class="product-stock ${lowStock ? "low" : ""}">${stock > 0 ? `${stock} disponibles` : "Sin stock"}</span>
				</div>
				<button class="add-cart-button" type="button" data-add-product="${product.id}" ${stock <= 0 ? "disabled" : ""}>
					${stock > 0 ? "Agregar al carrito" : "Agotado"}
				</button>
			</div>
		</article>`;
}

const fallbackImage = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80";

function attachImageFallbacks(container) {
	container.querySelectorAll("img").forEach(image => {
		image.addEventListener("error", () => {
			image.src = fallbackImage;
		}, { once: true });
	});
}

function renderAdminProducts() {
	if (!adminProductList) return;
	adminProductList.innerHTML = products.length
		? products.map(product => `
			<article class="admin-data-card">
				<div>
					<strong>${escapeHtml(product.nombre)}</strong>
					<p>${escapeHtml(product.categoria?.nombre || "Sin categoría")} · ${money(product.precio)} · Stock: ${product.stock}</p>
				</div>
				<div class="admin-actions">
					<button type="button" data-edit-product="${product.id}">Editar</button>
					<button type="button" class="danger-button" data-delete-product="${product.id}" data-product-name="${escapeHtml(product.nombre)}">Eliminar</button>
				</div>
			</article>`).join("")
		: `<div class="empty-state">Todavía no hay productos cargados.</div>`;
}

async function loadCategories() {
	try {
		categories = await apiRequest(`${API}/categorias`);
		const formSelect = document.querySelector("#product-category");
		const catalogSelect = document.querySelector("#catalog-category");
		const currentFormValue = formSelect.value;
		const currentCatalogValue = catalogSelect.value;
		formSelect.innerHTML = `<option value="">Sin categoría</option>` +
			categories.map(category => `<option value="${category.id}">${escapeHtml(category.nombre)}</option>`).join("");
		catalogSelect.innerHTML = `<option value="">Todas las categorías</option>` +
			categories.map(category => `<option value="${category.id}">${escapeHtml(category.nombre)}</option>`).join("");
		formSelect.value = currentFormValue;
		catalogSelect.value = currentCatalogValue;
		renderCategories();
		renderProducts();
	} catch (error) {
		showToast(error.message, true);
	}
}

function renderCategories() {
	const list = document.querySelector("#category-list");
	list.innerHTML = categories.length
		? categories.map(category => `
			<article class="admin-data-card">
				<div><strong>${escapeHtml(category.nombre)}</strong><p>${escapeHtml(category.descripcion || "Sin descripción")}</p></div>
				<div class="admin-actions">
					<button type="button" data-edit-category="${category.id}">Editar</button>
					<button type="button" class="danger-button" data-delete-category="${category.id}">Eliminar</button>
				</div>
			</article>`).join("")
		: `<div class="empty-state">No hay categorías registradas.</div>`;
}

async function loadStockAlert() {
	try {
		const lowStock = await apiRequest(`${API}/productos/stock-bajo?minimo=5`);
		document.querySelector("#low-stock-list").innerHTML = lowStock.length
			? lowStock.map(product => `
				<article class="admin-data-card">
					<div><strong>${escapeHtml(product.nombre)}</strong><p class="admin-stock-low">${product.stock === 0 ? "Sin stock" : `Quedan ${product.stock} unidades`}</p></div>
					<button type="button" data-edit-product="${product.id}">Actualizar stock</button>
				</article>`).join("")
			: `<div class="empty-state">No hay productos con stock bajo.</div>`;
	} catch (error) {
		showToast(error.message, true);
	}
}

async function loadUsers() {
	try {
		users = await apiRequest(`${API}/usuarios`);
		checkoutUserId = users.find(user => user.email === "demo@tiendaapex.com")?.id || users[0]?.id || null;
		const historySelect = document.querySelector("#history-user");
		const selectedUser = historySelect.value;
		historySelect.innerHTML = `<option value="">Todos</option>` + users.map(user =>
			`<option value="${user.id}">${escapeHtml(user.nombre)} — ${escapeHtml(user.email)}</option>`
		).join("");
		historySelect.value = selectedUser;
		document.querySelector("#checkout-user-note").textContent = checkoutUserId
			? `Pedido de demostración asociado a ${users.find(user => user.id === checkoutUserId)?.email}.`
			: "Agrega un usuario desde Administración para habilitar pedidos.";
		document.querySelector("#create-order").disabled = !checkoutUserId || cart.length === 0;
		document.querySelector("#users-list").innerHTML = users.length
			? users.map(user => `
				<article class="admin-data-card">
					<div><strong>${escapeHtml(user.nombre)}</strong><p>${escapeHtml(user.email)}</p></div>
				</article>`).join("")
			: `<div class="empty-state">No hay usuarios registrados.</div>`;
	} catch (error) {
		showToast(error.message, true);
	}
}

async function loadOrders() {
	try {
		const userId = document.querySelector("#history-user").value;
		const path = userId ? `${API}/pedidos?usuarioId=${encodeURIComponent(userId)}` : `${API}/pedidos`;
		const orders = await apiRequest(path);
		document.querySelector("#orders-list").innerHTML = orders.length
			? orders.map(order => {
				const lines = order.lineas.map(line =>
					`${escapeHtml(line.producto.nombre)} × ${line.cantidad}`
				).join(" · ");
				const closed = order.estado === "CANCELADO" || order.estado === "ENTREGADO";
				return `
					<article class="admin-data-card">
						<div>
							<strong>Pedido #${order.id} <span class="order-badge badge-${order.estado}">${escapeHtml(order.estado)}</span></strong>
							<p>${escapeHtml(order.usuario?.nombre || "Usuario")} · ${lines}</p>
							<p>Total: ${money(order.total)}</p>
						</div>
						${closed ? "" : `<label class="sr-only" for="state-${order.id}">Cambiar estado del pedido ${order.id}</label>
							<select id="state-${order.id}" data-order-state="${order.id}">
								<option value="">Cambiar estado...</option>
								<option value="PENDIENTE">Pendiente</option>
								<option value="CONFIRMADO">Confirmado</option>
								<option value="ENVIADO">Enviado</option>
								<option value="ENTREGADO">Entregado</option>
								<option value="CANCELADO">Cancelado</option>
							</select>`}
					</article>`;
			}).join("")
			: `<div class="empty-state">Todavía no hay pedidos.</div>`;
	} catch (error) {
		showToast(error.message, true);
	}
}

async function loadAdminData() {
	await Promise.all([loadProducts(), loadCategories(), loadUsers(), loadOrders(), loadStockAlert()]);
}

function renderCart() {
	const list = document.querySelector("#cart-list");
	const count = cart.reduce((total, item) => total + Number(item.cantidad || 0), 0);
	document.querySelector("#cart-count").textContent = count;
	document.querySelector("#checkout-items").textContent = `${count} ${count === 1 ? "producto" : "productos"}`;
	const total = cart.reduce((sum, item) => sum + Number(item.precio) * Number(item.cantidad), 0);
	document.querySelector("#cart-total").textContent = money(total);
	document.querySelector("#create-order").disabled = !checkoutUserId || cart.length === 0;
	if (!cart.length) {
		list.innerHTML = `<div class="empty-state">
			<h2>Tu carrito está esperando</h2>
			<p>Explora la tienda y agrega los productos que te gusten.</p>
			<button class="primary-button" type="button" data-view="productos">Ir a la tienda</button>
		</div>`;
		return;
	}
	list.innerHTML = cart.map(item => `
		<article class="cart-item">
			<img src="${escapeHtml(item.imagen || fallbackImage)}" alt="${escapeHtml(item.nombre)}">
			<div>
				<h3>${escapeHtml(item.nombre)}</h3>
				<p>Precio unitario: ${money(item.precio)}</p>
				<div class="quantity-control" aria-label="Cantidad">
					<button type="button" data-cart-change="${item.productoId}" data-delta="-1" aria-label="Quitar una unidad">−</button>
					<span>${item.cantidad}</span>
					<button type="button" data-cart-change="${item.productoId}" data-delta="1" aria-label="Agregar una unidad">+</button>
				</div>
			</div>
			<div class="cart-item-price">
				<strong>${money(item.precio * item.cantidad)}</strong>
				<button type="button" class="remove-cart-item" data-cart-remove="${item.productoId}">Quitar</button>
			</div>
		</article>`).join("");
	attachImageFallbacks(list);
}

function addToCart(productId) {
	const product = products.find(item => item.id === productId);
	if (!product) {
		showToast("No se encontró el producto.", true);
		return;
	}
	const cartItem = cart.find(item => item.productoId === productId);
	if ((cartItem?.cantidad || 0) >= product.stock) {
		showToast("No hay más unidades disponibles de este producto.", true);
		return;
	}
	if (cartItem) {
		cartItem.cantidad += 1;
	} else {
		cart.push({
			productoId: product.id,
			nombre: product.nombre,
			precio: product.precio,
			imagen: product.imagen || "",
			cantidad: 1
		});
	}
	saveCart();
	showToast(`${product.nombre} se agregó al carrito.`);
}

function changeCartQuantity(productId, delta) {
	const item = cart.find(candidate => candidate.productoId === productId);
	if (!item) return;
	if (delta > 0) {
		const product = products.find(candidate => candidate.id === productId);
		if (!product || item.cantidad >= product.stock) {
			showToast("No hay más unidades disponibles de este producto.", true);
			return;
		}
	}
	item.cantidad += delta;
	if (item.cantidad <= 0) {
		cart = cart.filter(candidate => candidate.productoId !== productId);
	}
	saveCart();
}

function resetProductForm() {
	productForm.reset();
	document.querySelector("#product-id").value = "";
	document.querySelector("#product-form-title").textContent = "Agregar producto";
	productFormPanel.hidden = true;
}

async function editProduct(id) {
	try {
		const product = await apiRequest(`${API}/productos/${id}`);
		document.querySelector("#product-id").value = product.id;
		document.querySelector("#product-name").value = product.nombre;
		document.querySelector("#product-price").value = product.precio;
		document.querySelector("#product-stock").value = product.stock;
		document.querySelector("#product-description").value = product.descripcion || "";
		document.querySelector("#product-image").value = product.imagen || "";
		document.querySelector("#product-category").value = product.categoria?.id || "";
		document.querySelector("#product-form-title").textContent = "Actualizar producto";
		productFormPanel.hidden = false;
		productFormPanel.scrollIntoView({ behavior: "smooth", block: "center" });
	} catch (error) {
		showToast(error.message, true);
	}
}

function openDeleteModal(id, name) {
	pendingDeleteId = id;
	pendingDeleteName = name;
	document.querySelector("#confirm-message").textContent =
		`¿Deseas eliminar "${name}"? Esta acción no se puede deshacer.`;
	document.querySelector("#confirm-modal").hidden = false;
}

async function deleteProduct() {
	if (pendingDeleteId === null) return;
	try {
		await apiRequest(`${API}/productos/${pendingDeleteId}`, { method: "DELETE" });
		cart = cart.filter(item => item.productoId !== pendingDeleteId);
		saveCart();
		document.querySelector("#confirm-modal").hidden = true;
		showToast(`Se eliminó ${pendingDeleteName}.`);
		pendingDeleteId = null;
		await loadAdminData();
	} catch (error) {
		showToast(error.message, true);
	}
}

async function editCategory(id) {
	try {
		const category = await apiRequest(`${API}/categorias/${id}`);
		document.querySelector("#category-id").value = category.id;
		document.querySelector("#category-name").value = category.nombre;
		document.querySelector("#category-description").value = category.descripcion || "";
		document.querySelector("#category-form").hidden = false;
		document.querySelector("#category-form").scrollIntoView({ behavior: "smooth", block: "center" });
	} catch (error) {
		showToast(error.message, true);
	}
}

async function deleteCategory(id) {
	if (!window.confirm("¿Deseas eliminar esta categoría?")) return;
	try {
		await apiRequest(`${API}/categorias/${id}`, { method: "DELETE" });
		showToast("Categoría eliminada.");
		await Promise.all([loadCategories(), loadProducts()]);
	} catch (error) {
		showToast(error.message, true);
	}
}

async function createOrder() {
	if (!checkoutUserId) {
		showToast("No hay un usuario de prueba disponible. Agrega uno en Administración.", true);
		return;
	}
	if (!cart.length) {
		showToast("Agrega productos al carrito antes de continuar.", true);
		return;
	}
	try {
		const order = await apiRequest(`${API}/pedidos`, {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify({
				usuarioId: checkoutUserId,
				lineas: cart.map(item => ({ productoId: item.productoId, cantidad: item.cantidad }))
			})
		});
		cart = [];
		saveCart();
		const result = document.querySelector("#checkout-result");
		result.textContent = `¡Gracias! El pedido #${order.id} se creó y quedó pendiente de confirmación.`;
		result.hidden = false;
		showToast("Pedido creado correctamente.");
		await Promise.all([loadProducts(), loadOrders(), loadStockAlert()]);
	} catch (error) {
		showToast(error.message, true);
	}
}

async function changeOrderState(id, state) {
	if (!state) return;
	try {
		await apiRequest(`${API}/pedidos/${id}/estado?estado=${encodeURIComponent(state)}`, { method: "PATCH" });
		showToast("Estado del pedido actualizado.");
		await Promise.all([loadOrders(), loadProducts(), loadStockAlert()]);
	} catch (error) {
		showToast(error.message, true);
		await loadOrders();
	}
}

document.querySelectorAll("[data-view]").forEach(button => {
	button.addEventListener("click", event => {
		event.preventDefault();
		showView(button.dataset.view);
	});
});
document.querySelector("#admin-entry").addEventListener("click", () => showView("administracion"));
document.querySelector("#back-to-store").addEventListener("click", () => showView("productos"));
document.querySelector("#search-form").addEventListener("submit", event => {
	event.preventDefault();
	loadProducts(document.querySelector("#product-search").value.trim());
});
document.querySelector("#catalog-category").addEventListener("change", renderProducts);
document.querySelector("#product-grid").addEventListener("click", event => {
	const button = event.target.closest("[data-add-product]");
	if (button) addToCart(Number(button.dataset.addProduct));
});
document.querySelector("#cart-list").addEventListener("click", event => {
	const change = event.target.closest("[data-cart-change]");
	const remove = event.target.closest("[data-cart-remove]");
	const navigate = event.target.closest("[data-view]");
	if (change) changeCartQuantity(Number(change.dataset.cartChange), Number(change.dataset.delta));
	if (remove) {
		cart = cart.filter(item => item.productoId !== Number(remove.dataset.cartRemove));
		saveCart();
	}
	if (navigate) showView(navigate.dataset.view);
});
adminProductList.addEventListener("click", event => {
	const edit = event.target.closest("[data-edit-product]");
	const remove = event.target.closest("[data-delete-product]");
	if (edit) editProduct(Number(edit.dataset.editProduct));
	if (remove) openDeleteModal(Number(remove.dataset.deleteProduct), remove.dataset.productName);
});
document.querySelector("#low-stock-list").addEventListener("click", event => {
	const edit = event.target.closest("[data-edit-product]");
	if (edit) editProduct(Number(edit.dataset.editProduct));
});
document.querySelector("#category-list").addEventListener("click", event => {
	const edit = event.target.closest("[data-edit-category]");
	const remove = event.target.closest("[data-delete-category]");
	if (edit) editCategory(Number(edit.dataset.editCategory));
	if (remove) deleteCategory(Number(remove.dataset.deleteCategory));
});
document.querySelector("#orders-list").addEventListener("change", event => {
	const select = event.target.closest("[data-order-state]");
	if (select) changeOrderState(Number(select.dataset.orderState), select.value);
});
document.querySelector("#history-user").addEventListener("change", loadOrders);
document.querySelectorAll(".admin-tab").forEach(tab => {
	tab.addEventListener("click", () => {
		document.querySelectorAll(".admin-tab").forEach(item => item.classList.toggle("active", item === tab));
		document.querySelectorAll(".admin-panel").forEach(panel =>
			panel.classList.toggle("active", panel.id === tab.dataset.adminPanel)
		);
	});
});
document.querySelector("#new-product").addEventListener("click", () => {
	resetProductForm();
	document.querySelector("#product-form-title").textContent = "Agregar producto";
	productFormPanel.hidden = false;
	productFormPanel.scrollIntoView({ behavior: "smooth", block: "center" });
});
document.querySelector("#cancel-product").addEventListener("click", resetProductForm);
productForm.addEventListener("submit", async event => {
	event.preventDefault();
	const id = document.querySelector("#product-id").value;
	const categoryId = document.querySelector("#product-category").value;
	const payload = {
		nombre: document.querySelector("#product-name").value.trim(),
		descripcion: document.querySelector("#product-description").value.trim(),
		precio: Number(document.querySelector("#product-price").value),
		imagen: document.querySelector("#product-image").value.trim(),
		stock: Number(document.querySelector("#product-stock").value),
		categoria: categoryId ? { id: Number(categoryId) } : null
	};
	try {
		await apiRequest(id ? `${API}/productos/${id}` : `${API}/productos`, {
			method: id ? "PUT" : "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(payload)
		});
		resetProductForm();
		showToast(id ? "Producto actualizado." : "Producto agregado.");
		await loadAdminData();
	} catch (error) {
		showToast(error.message, true);
	}
});
document.querySelector("#new-category").addEventListener("click", () => {
	document.querySelector("#category-form").reset();
	document.querySelector("#category-id").value = "";
	document.querySelector("#category-form").hidden = false;
});
document.querySelector("#cancel-category").addEventListener("click", () => {
	document.querySelector("#category-form").hidden = true;
});
document.querySelector("#category-form").addEventListener("submit", async event => {
	event.preventDefault();
	const id = document.querySelector("#category-id").value;
	const payload = {
		nombre: document.querySelector("#category-name").value.trim(),
		descripcion: document.querySelector("#category-description").value.trim()
	};
	try {
		await apiRequest(id ? `${API}/categorias/${id}` : `${API}/categorias`, {
			method: id ? "PUT" : "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(payload)
		});
		document.querySelector("#category-form").hidden = true;
		showToast(id ? "Categoría actualizada." : "Categoría creada.");
		await Promise.all([loadCategories(), loadProducts()]);
	} catch (error) {
		showToast(error.message, true);
	}
});
document.querySelector("#user-form").addEventListener("submit", async event => {
	event.preventDefault();
	const payload = {
		nombre: document.querySelector("#user-name").value.trim(),
		email: document.querySelector("#user-email").value.trim()
	};
	try {
		await apiRequest(`${API}/usuarios`, {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(payload)
		});
		event.target.reset();
		showToast("Usuario agregado.");
		await loadUsers();
	} catch (error) {
		showToast(error.message, true);
	}
});
document.querySelector("#create-order").addEventListener("click", createOrder);
document.querySelector("#clear-cart").addEventListener("click", () => {
	cart = [];
	saveCart();
	document.querySelector("#checkout-result").hidden = true;
});
document.querySelector("#confirm-delete").addEventListener("click", deleteProduct);
document.querySelector("#cancel-delete").addEventListener("click", () => {
	pendingDeleteId = null;
	document.querySelector("#confirm-modal").hidden = true;
});

renderCart();
Promise.all([loadProducts(), loadCategories(), loadUsers(), loadStockAlert()]);

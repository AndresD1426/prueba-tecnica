const API_URL = 'http://localhost:8080/productos';
const mensaje = document.getElementById('mensaje');

window.onload = cargarTodos;

function cargarTodos() {
  mensaje.innerHTML = '';
  axios.get(API_URL)
    .then(res => mostrarProductos(res.data))
    .catch(err => mostrarError('Error al cargar productos: ' + err.message));
}

function buscarPorId() {
  const id = document.getElementById('idInput').value.trim();
  if (!id || id <= 0) return mostrarError('Ingrese un ID válido');
  mensaje.innerHTML = 'Buscando...';
  axios.get(`${API_URL}/${id}`)
    .then(res => mostrarProductos([res.data]))
    .catch(err => {
      const detalle = err.response?.data?.detalle || 'Producto no encontrado';
      mostrarError(detalle);
      mostrarProductos([]);
    });
}

function buscarPorCategoria() {
  const categoria = document.getElementById('categoriaInput').value.trim();
  if (!categoria) return mostrarError('Ingrese una categoría');
  mensaje.innerHTML = 'Buscando...';
  axios.get(`${API_URL}/categoria/${encodeURIComponent(categoria)}`)
    .then(res => {
      mostrarProductos(res.data);
      mostrarExito(`Categoría "${categoria}": ${res.data.length} encontrado(s)`);
    })
    .catch(err => {
      const detalle = err.response?.data?.detalle || 'Categoría inválida';
      mostrarError(detalle);
      mostrarProductos([]);
    });
}

function mostrarProductos(productos) {
  const tabla = document.getElementById('tablaProductos');
  if (!productos || productos.length === 0) {
    tabla.innerHTML = '<tr><td colspan="6">No se encontraron productos</td></tr>';
    return;
  }
  tabla.innerHTML = productos.map(p => `
    <tr>
      <td><strong>${p.id}</strong></td>
      <td>${p.nombre}</td>
      <td>${Number(p.precio).toFixed(2)} €</td>
      <td>${p.cantidadDisponible}</td>
      <td><strong>${p.categoria}</strong></td>
      <td>${p.descripcion || '-'}</td>
    </tr>
  `).join('');
}

function mostrarError(texto) {
  mensaje.innerHTML = `<div class="error">${texto}</div>`;
}

function mostrarExito(texto) {
  mensaje.innerHTML = `<div class="success">${texto}</div>`;
}
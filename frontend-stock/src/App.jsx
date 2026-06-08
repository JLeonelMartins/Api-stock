import { useEffect, useState } from "react";
import "./App.css";

const API_BASE_URL = "http://localhost:8088/api/stock";

function App() {
  const [products, setProducts] = useState([]);
  const [movements, setMovements] = useState([]);

  const [productForm, setProductForm] = useState({
    name: "",
    description: "",
    barcode: "",
    price: "",
    minimumStock: "",
  });

  const [movementForm, setMovementForm] = useState({
    productId: "",
    movementType: "ENTRADA",
    quantity: "",
    reason: "",
  });

  const [loadingProducts, setLoadingProducts] = useState(false);
  const [loadingMovements, setLoadingMovements] = useState(false);
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadProducts();
    loadMovements();
  }, []);

  const getErrorMessage = async (response, defaultMessage) => {
    try {
      const errorData = await response.json();
      return errorData.message || defaultMessage;
    } catch {
      return defaultMessage;
    }
  };

  const loadProducts = async () => {
    try {
      setLoadingProducts(true);

      const response = await fetch(`${API_BASE_URL}/products`);

      if (!response.ok) {
        throw new Error("Error al obtener productos");
      }

      const data = await response.json();
      setProducts(data);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingProducts(false);
    }
  };

  const loadMovements = async () => {
    try {
      setLoadingMovements(true);

      const response = await fetch(`${API_BASE_URL}/movements`);

      if (!response.ok) {
        throw new Error("Error al obtener movimientos");
      }

      const data = await response.json();
      setMovements(data);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoadingMovements(false);
    }
  };

  const handleProductChange = (event) => {
    const { name, value } = event.target;

    setProductForm({
      ...productForm,
      [name]: value,
    });
  };

  const handleMovementChange = (event) => {
    const { name, value } = event.target;

    setMovementForm({
      ...movementForm,
      [name]: value,
    });
  };

  const createProduct = async (event) => {
    event.preventDefault();

    try {
      const newProduct = {
        name: productForm.name,
        description: productForm.description,
        barcode: productForm.barcode,
        price: Number(productForm.price),
        minimumStock: Number(productForm.minimumStock),
      };

      const response = await fetch(`${API_BASE_URL}/products`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(newProduct),
      });

      if (!response.ok) {
        const errorMessage = await getErrorMessage(
          response,
          "Error al crear producto"
        );
        throw new Error(errorMessage);
      }

      setMessage("Producto creado correctamente");

      setProductForm({
        name: "",
        description: "",
        barcode: "",
        price: "",
        minimumStock: "",
      });

      await loadProducts();
    } catch (error) {
      setMessage(error.message);
    }
  };

  const createMovement = async (event) => {
    event.preventDefault();

    try {
      const newMovement = {
        productId: Number(movementForm.productId),
        movementType: movementForm.movementType,
        quantity: Number(movementForm.quantity),
        reason: movementForm.reason,
      };

      const response = await fetch(`${API_BASE_URL}/movements`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(newMovement),
      });

      if (!response.ok) {
        const errorMessage = await getErrorMessage(
          response,
          "Error al registrar movimiento"
        );
        throw new Error(errorMessage);
      }

      setMessage("Movimiento registrado correctamente");

      setMovementForm({
        productId: "",
        movementType: "ENTRADA",
        quantity: "",
        reason: "",
      });

      await loadProducts();
      await loadMovements();
    } catch (error) {
      setMessage(error.message);
    }
  };

  return (
    <div className="app-container">
      <h1>Sistema de Stock</h1>
      <p className="subtitle">Almacén - Gestión básica de productos</p>

      {message && <p className="global-message">{message}</p>}

      <section className="card">
        <h2>Crear producto</h2>

        <form onSubmit={createProduct} className="product-form">
          <input
            type="text"
            name="name"
            placeholder="Nombre del producto"
            value={productForm.name}
            onChange={handleProductChange}
            required
          />

          <input
            type="text"
            name="description"
            placeholder="Descripción"
            value={productForm.description}
            onChange={handleProductChange}
          />

          <input
            type="text"
            name="barcode"
            placeholder="Código de barras"
            value={productForm.barcode}
            onChange={handleProductChange}
          />

          <input
            type="number"
            name="price"
            placeholder="Precio"
            value={productForm.price}
            onChange={handleProductChange}
            required
          />

          <input
            type="number"
            name="minimumStock"
            placeholder="Stock mínimo"
            value={productForm.minimumStock}
            onChange={handleProductChange}
            required
          />

          <button type="submit">Guardar producto</button>
        </form>
      </section>

      <section className="card">
        <div className="section-header">
          <h2>Productos</h2>
          <button onClick={loadProducts}>Actualizar</button>
        </div>

        {loadingProducts ? (
          <p>Cargando productos...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Código</th>
                <th>Precio</th>
                <th>Stock actual</th>
                <th>Stock mínimo</th>
                <th>Activo</th>
              </tr>
            </thead>

            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.id}</td>
                  <td>{product.name}</td>
                  <td>{product.barcode}</td>
                  <td>${product.price}</td>
                  <td>{product.currentStock}</td>
                  <td>{product.minimumStock}</td>
                  <td>{product.active ? "Sí" : "No"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="card">
        <h2>Registrar movimiento</h2>

        <form onSubmit={createMovement} className="movement-form">
          <select
            name="productId"
            value={movementForm.productId}
            onChange={handleMovementChange}
            required
          >
            <option value="">Seleccionar producto</option>

            {products.map((product) => (
              <option key={product.id} value={product.id}>
                {product.name} - Stock actual: {product.currentStock}
              </option>
            ))}
          </select>

          <select
            name="movementType"
            value={movementForm.movementType}
            onChange={handleMovementChange}
            required
          >
            <option value="ENTRADA">ENTRADA</option>
            <option value="SALIDA">SALIDA</option>
            <option value="AJUSTE">AJUSTE</option>
          </select>

          <input
            type="number"
            name="quantity"
            placeholder="Cantidad"
            value={movementForm.quantity}
            onChange={handleMovementChange}
            required
          />

          <input
            type="text"
            name="reason"
            placeholder="Motivo"
            value={movementForm.reason}
            onChange={handleMovementChange}
          />

          <button type="submit">Registrar movimiento</button>
        </form>
      </section>

      <section className="card">
        <div className="section-header">
          <h2>Historial de movimientos</h2>
          <button onClick={loadMovements}>Actualizar</button>
        </div>

        {loadingMovements ? (
          <p>Cargando movimientos...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Producto</th>
                <th>Tipo</th>
                <th>Cantidad</th>
                <th>Stock posterior</th>
                <th>Motivo</th>
                <th>Fecha</th>
              </tr>
            </thead>

            <tbody>
              {movements.map((movement) => (
                <tr key={movement.id}>
                  <td>{movement.id}</td>
                  <td>{movement.productName}</td>
                  <td>{movement.movementType}</td>
                  <td>{movement.quantity}</td>
                  <td>{movement.stockAfterMovement}</td>
                  <td>{movement.reason}</td>
                  <td>
                    {movement.createdAt
                      ? new Date(movement.createdAt).toLocaleString()
                      : ""}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  );
}

export default App;
# FruitVendorApp - POS System

## 📋 Descripción
Aplicación Java 17 de punto de venta (POS) para un vendedor de bebidas de frutas. Gestiona inventario, cálculo de precios y reportes de ventas diarias.

---

## 🏗️ Arquitectura

### Estructura de Carpetas
```
src/
├── VendorApp.java           (Main - UI y menú principal)
├── model/                   (Modelos de datos)
│   ├── Ingredient.java      (Ingrediente con cantidad y costo)
│   ├── DrinkOrder.java      (Orden de bebida con sabores y precio)
│   ├── DrinkSize.java       (Tamaño: Pequeño, Mediano, Grande)
│   ├── FruitFlavor.java     (Sabores: Fresa, Plátano, Mango)
│   └── SaleRecord.java      (Registro de venta con fecha)
├── service/                 (Lógica de negocio)
│   ├── InventoryService.java    (Gestión de stock)
│   └── SalesService.java        (Procesamiento de ventas)
└── util/
    └── ConsoleUtils.java    (Utilidades de pantalla)
```

---

## 🔑 Componentes Principales

### Model (Datos)
| Clase | Responsabilidad |
|-------|-----------------|
| **Ingredient** | Almacena: nombre, cantidad, unidad, costo/unidad |
| **DrinkOrder** | Construcción de bebida con sabores (Builder pattern) |
| **DrinkSize** | Enum: SMALL (250ml), MEDIUM (300ml), LARGE (500ml) |
| **FruitFlavor** | Enum: STRAWBERRY, BANANA, MANGO con densidad de grano |
| **SaleRecord** | Timestamp + DrinkOrder para historial |

### Service (Lógica)
| Clase | Responsabilidad |
|-------|-----------------|
| **InventoryService** | ✅ Validar disponibilidad<br>✅ Deducir stock<br>✅ Calcular costo de producción<br>✅ Alertas de bajo stock |
| **SalesService** | ✅ Procesar ventas<br>✅ Calcular precio final<br>✅ Generar reportes diarios |

### UI (VendorApp)
- Menú de 5 opciones
- Entrada de usuario validada
- Visualización de inventario y reportes

---

## 💾 Inventario Inicial

```
Strawberries    5,000 g    @ $0.003/g
Bananas         6,000 g    @ $0.0015/g
Mangoes         7,000 g    @ $0.0025/g
Ice             9,000 ml   @ $0.0002/ml
Condensed Milk  6,000 ml   @ $0.005/ml
Sugar           2,400 g    @ $0.0008/g
```

---

## 📊 Flujo de Venta

```
1. Elegir Sabor(es)  
    ↓
2. Elegir Tamaño  
    ↓
3. checkAvailability()  
    ↓
4. Confirmar (y/n)  
    ↓
5. consumeIngredients() + SaleRecord  
    ↓
6. Mostrar Costo/Ganancia
```

---

## 🔧 Características Técnicas

- **Java 17**: var keyword, records potenciales
- **Locale.US**: Números con punto (.) no coma (,)
- **Builder Pattern**: DrinkOrder.Builder para composición
- **LinkedHashMap**: Preserva orden de inventario
- **Unmodifiable Collections**: Protege datos internos

---

## 🍹 Receta Base (por 100ml)

```
Blended Fruit: 50ml
Ice:           30ml
Condensed Milk: 20ml
Sugar:         8g
```

**Escalado automático según tamaño**

---

## 💰 Precios de Venta (Base)

| Sabor | Pequeño | Mediano | Grande |
|-------|---------|---------|--------|
| Fresa | $0.88 | $1.05 | $1.75 |
| Plátano | $0.70 | $0.84 | $1.40 |
| Mango | $0.98 | $1.18 | $1.96 |

**Aumento del 20% por cada sabor adicional (mix)**

---

## 🚀 Compilar y Ejecutar

```bash
# Compilar
javac -d bin -sourcepath src src/VendorApp.java

# Ejecutar
java -cp bin VendorApp
```

---

## ✅ Menú Principal

```
1. Ver inventario actual
2. Vender bebida de un sabor
3. Vender bebida mixta
4. Ver reporte diario de ventas
5. Salir
```

---


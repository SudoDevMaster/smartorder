// ==============================================
// INICIALIZACIÓN DE BASE DE DATOS PARA PRODUCTOS
// ==============================================
db = db.getSiblingDB('smart_product');

// Crear usuario de aplicación para productos
db.createUser({
  user: 'admin',
  pwd: 'admin123',
  roles: [{ role: 'readWrite', db: 'smart_product' }]
});

// Insertar productos iniciales (colección: product)
const productos = [
  {
    uuid: "550e8400-e29b-41d4-a716-446655440001",
    name: "Teclado Mecánico RGB Gaming",
    description: "Teclado mecánico con switches azules, retroiluminación RGB personalizable y teclas anti-ghosting",
    category: "ELECTRONICS",
    attributes: {
      "color": "Negro",
      "switch_type": "Cherry MX Blue",
      "connectivity": "USB-C",
      "layout": "QWERTY",
      "material": "Aleación de aluminio"
    },
    price: 129.99,
    quantity: 25.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440002",
    name: "Mouse Inalámbrico Ergonómico",
    description: "Mouse ergonómico inalámbrico con sensor óptico de alta precisión y batería recargable de larga duración",
    category: "ELECTRONICS",
    attributes: {
      "color": "Gris",
      "connectivity": "Bluetooth 5.0",
      "sensor": "Óptico 1600 DPI",
      "battery": "Recargable Li-ion",
      "design": "Ergonómico"
    },
    price: 45.99,
    quantity: 40.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440003",
    name: "Monitor Curvo 27'' QHD",
    description: "Monitor curvo de 27 pulgadas con resolución QHD 2560x1440, panel VA y frecuencia de 144Hz",
    category: "ELECTRONICS",
    attributes: {
      "screen_size": "27 pulgadas",
      "resolution": "2560x1440",
      "panel_type": "VA",
      "refresh_rate": "144Hz",
      "curvature": "1800R"
    },
    price: 349.99,
    quantity: 15.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440004",
    name: "Audífonos Bluetooth Premium",
    description: "Audífonos inalámbricos con cancelación activa de ruido, batería de 30 horas y carga rápida",
    category: "ELECTRONICS",
    attributes: {
      "color": "Negro mate",
      "connectivity": "Bluetooth 5.2",
      "noise_cancelling": "Activa",
      "battery_life": "30 horas",
      "charging": "USB-C carga rápida"
    },
    price: 89.99,
    quantity: 35.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440005",
    name: "Webcam HD 1080p",
    description: "Webcam Full HD 1080p con micrófono integrado, enfoque automático y lente gran angular",
    category: "ELECTRONICS",
    attributes: {
      "resolution": "1920x1080",
      "fps": "30 fps",
      "microphone": "Estéreo integrado",
      "focus": "Automático",
      "field_of_view": "90 grados"
    },
    price: 59.99,
    quantity: 50.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440006",
    name: "SSD Interno 1TB NVMe",
    description: "Disco sólido interno NVMe PCIe Gen4 de 1TB con velocidades de lectura hasta 7000 MB/s",
    category: "HARDWARE",
    attributes: {
      "capacity": "1TB",
      "interface": "NVMe PCIe Gen4",
      "form_factor": "M.2 2280",
      "read_speed": "7000 MB/s",
      "write_speed": "6000 MB/s"
    },
    price: 149.99,
    quantity: 20.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "550e8400-e29b-41d4-a716-446655440007",
    name: "Silla Gaming Ergonómica",
    description: "Silla gaming con respaldo alto, soporte lumbar ajustable, reposabrazos 4D y reclinación 180°",
    category: "FURNITURE",
    attributes: {
      "color": "Negro/Rojo",
      "material": "Cuero sintético",
      "max_weight": "150kg",
      "adjustments": "Altura, lumbar, reposabrazos",
      "recline": "90-180 grados"
    },
    price: 299.99,
    quantity: 12.0,
    is_active: true,
    created_at: new Date(),
    updated_at: new Date()
  }
];

db.product.insertMany(productos);

print("✅ Base de datos 'smart_product' inicializada correctamente con " + productos.length + " productos de ejemplo.");

// ==============================================
// INICIALIZACIÓN DE BASE DE DATOS PARA INVENTARIO
// ==============================================
db = db.getSiblingDB('smart_inventory');

// Crear usuario de aplicación para inventario
db.createUser({
  user: 'admin',
  pwd: 'admin123',
  roles: [{ role: 'readWrite', db: 'smart_inventory' }]
});

// Insertar registros de inventario iniciales (colección: inventory)
const inventarios = [
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440001",
    product_uuid: "550e8400-e29b-41d4-a716-446655440001",
    category: "ELECTRONICS",
    quantity: 25.0,
    reserved_quantity: 3.0,
    ware_house_location: "ALMACEN_PRINCIPAL",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440002",
    product_uuid: "550e8400-e29b-41d4-a716-446655440002",
    category: "ELECTRONICS",
    quantity: 40.0,
    reserved_quantity: 5.0,
    ware_house_location: "ALMACEN_PRINCIPAL",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440003",
    product_uuid: "550e8400-e29b-41d4-a716-446655440003",
    category: "ELECTRONICS",
    quantity: 15.0,
    reserved_quantity: 2.0,
    ware_house_location: "ALMACEN_SECUNDARIO",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440004",
    product_uuid: "550e8400-e29b-41d4-a716-446655440004",
    category: "ELECTRONICS",
    quantity: 35.0,
    reserved_quantity: 4.0,
    ware_house_location: "ALMACEN_PRINCIPAL",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440005",
    product_uuid: "550e8400-e29b-41d4-a716-446655440005",
    category: "ELECTRONICS",
    quantity: 50.0,
    reserved_quantity: 8.0,
    ware_house_location: "ALMACEN_PRINCIPAL",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440006",
    product_uuid: "550e8400-e29b-41d4-a716-446655440006",
    category: "HARDWARE",
    quantity: 20.0,
    reserved_quantity: 2.0,
    ware_house_location: "ALMACEN_TECNOLOGIA",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    uuid: "inv-550e8400-e29b-41d4-a716-446655440007",
    product_uuid: "550e8400-e29b-41d4-a716-446655440007",
    category: "FURNITURE",
    quantity: 12.0,
    reserved_quantity: 1.0,
    ware_house_location: "ALMACEN_MUEBLES",
    status: "ACTIVE",
    created_at: new Date(),
    updated_at: new Date()
  }
];

db.inventory.insertMany(inventarios);

print("✅ Base de datos 'smart_inventory' inicializada correctamente con " + inventarios.length + " registros de inventario.");

// ==============================================
// RESUMEN DE INICIALIZACIÓN
// ==============================================
print("🎯 RESUMEN DE INICIALIZACIÓN:");
print("📦 Productos creados: " + productos.length);
print("📊 Inventarios creados: " + inventarios.length);
print("🏪 Almacenes disponibles: ALMACEN_PRINCIPAL, ALMACEN_SECUNDARIO, ALMACEN_TECNOLOGIA, ALMACEN_MUEBLES");
print("📋 Categorías: ELECTRONICS, HARDWARE, FURNITURE");
print("✅ Sistema listo para usar con datos de prueba completos");

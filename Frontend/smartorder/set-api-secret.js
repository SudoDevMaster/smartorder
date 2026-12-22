// Copia API_SECRET al entorno de Angular al construir la imagen.
const fs = require('fs');

const file = 'src/app/enviroment/enviroment.ts';
const pattern = /apiSecretKey: '.*'/;
const source = fs.readFileSync(file, 'utf8');

if (!pattern.test(source)) {
  throw new Error(`No se encontró apiSecretKey en ${file}`);
}

const secret = JSON.stringify(process.env.API_SECRET);
fs.writeFileSync(file, source.replace(pattern, () => `apiSecretKey: ${secret}`));

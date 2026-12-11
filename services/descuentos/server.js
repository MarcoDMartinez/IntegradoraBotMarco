'use strict';

const http = require('node:http');

function createServer(discountPercent) {
  if (!Number.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
    throw new Error('DESCUENTO_PORCENTAJE debe ser un numero entre 0 y 100');
  }

  return http.createServer((request, response) => {
    const url = new URL(request.url, 'http://localhost');
    if (request.method !== 'GET' || url.pathname !== '/descuento') {
      sendJson(response, 404, { error: 'Ruta no encontrada' });
      return;
    }

    const rawPrice = url.searchParams.get('precio');
    const price = Number(rawPrice);
    if (rawPrice === null || rawPrice.trim() === '' || !Number.isFinite(price) || price < 0) {
      sendJson(response, 400, { error: 'El parametro precio debe ser un numero mayor o igual a cero' });
      return;
    }

    sendJson(response, 200, { porcentaje: discountPercent });
  });
}

function sendJson(response, status, body) {
  response.writeHead(status, { 'content-type': 'application/json; charset=utf-8' });
  response.end(JSON.stringify(body));
}

if (require.main === module) {
  const discountPercent = Number(process.env.DESCUENTO_PORCENTAJE ?? '10');
  const port = Number(process.env.PORT ?? '3001');
  const server = createServer(discountPercent);
  server.listen(port, '0.0.0.0', () => {
    console.log(`Servicio de descuentos escuchando en el puerto ${port}`);
  });
}

module.exports = { createServer };

'use strict';

const assert = require('node:assert/strict');
const { after, before, test } = require('node:test');
const { createServer } = require('./server');

const server = createServer(10);
let baseUrl;

before(async () => {
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  baseUrl = `http://127.0.0.1:${server.address().port}`;
});

after(async () => {
  await new Promise((resolve, reject) => server.close((error) => error ? reject(error) : resolve()));
});

test('returns the configured discount for a valid price', async () => {
  const response = await fetch(`${baseUrl}/descuento?precio=250`);
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), { porcentaje: 10 });
});

test('rejects invalid prices', async () => {
  for (const price of ['-1', '']) {
    const response = await fetch(`${baseUrl}/descuento?precio=${price}`);
    assert.equal(response.status, 400);
  }
});

test('exposes no other routes', async () => {
  const response = await fetch(`${baseUrl}/`);
  assert.equal(response.status, 404);
});

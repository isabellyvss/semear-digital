// Gera capturas de tela do sistema rodando (evidências de funcionamento), com dados fictícios.
import { chromium } from 'playwright';

const base = 'http://localhost:8080';
const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
const foto = (nome) => page.screenshot({ path: `evidencias/${nome}.png`, fullPage: true });

await page.goto(base);
await page.fill('#usuario', 'coordenacao');
await page.fill('#senha', 'troque-esta-senha');
await foto('01-login');
await page.click('#form-login button[type=submit]');
await page.waitForSelector('#tela-inicio:not(.hidden)');
await page.waitForTimeout(500);
await foto('02-inicio-alerta-estoque');

await page.click('#tela-inicio [data-ir="tela-entrega"]');
await page.fill('#busca', 'mar');
await page.waitForSelector('#lista-familias li');
await page.waitForTimeout(400);
await page.click('#lista-familias li >> nth=0 >> button');
await foto('03-busca-e-confirmacao');

await page.click('#btn-confirmar');
await page.waitForSelector('#tela-resultado:not(.hidden)');
await foto('04-entrega-registrada');

// Segunda entrega para a mesma família: deve ser bloqueada
await page.click('#tela-resultado [data-ir="tela-entrega"]');
await page.fill('#busca', 'Maria Aparecida');
await page.waitForSelector('#lista-familias li');
await page.waitForTimeout(400);
await foto('05-busca-com-bairro');
await page.click('#lista-familias li >> nth=0 >> button');
await page.click('#btn-confirmar');
await page.waitForSelector('#tela-resultado:not(.hidden)');
await foto('06-bloqueio-duplicidade');

// Mais duas entregas para o óleo ficar abaixo do mínimo
for (const nome of ['Mariana', 'Marcos']) {
  await page.click('#tela-resultado [data-ir="tela-entrega"]');
  await page.fill('#busca', nome);
  await page.waitForSelector('#lista-familias li');
  await page.waitForTimeout(400);
  await page.click('#lista-familias li >> nth=0 >> button');
  await page.click('#btn-confirmar');
  await page.waitForSelector('#tela-resultado:not(.hidden)');
}
await foto('07-alerta-oleo-abaixo-do-minimo');

await page.click('#tela-resultado [data-ir="tela-inicio"]');
await page.click('#tela-inicio [data-ir="tela-estoque"]');
await page.waitForSelector('#lista-itens li');
await foto('08-estoque');

// Busca pelos últimos dígitos do telefone (ajuste da 1ª validação)
await page.click('#tela-estoque [data-ir="tela-inicio"]');
await page.click('#tela-inicio [data-ir="tela-entrega"]');
await page.fill('#busca', '0387');
await page.waitForSelector('#lista-familias li');
await page.waitForTimeout(400);
await foto('09-busca-por-telefone');

await browser.close();

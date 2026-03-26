const { chromium } = require('playwright');
const fs = require('fs');

i = 0;

(async () => {
  // connect to existing browser
  const browser = await chromium.connectOverCDP('http://localhost:9222');

  const context = browser.contexts()[0];
  const page = await context.newPage();

  const data = JSON.parse(fs.readFileSync('testGenPlaylist5.json', 'utf-8'));

  await page.goto(`https://music.youtube.com/watch?v=${data[i]}`);
  page.on('framenavigated', frame => {
    if (frame === page.mainFrame()) {
      currUrl = `https://music.youtube.com/watch?v=${data[i]}`
      nextUrl = `https://music.youtube.com/watch?v=${data[i + 1]}`

      if (frame.url() != nextUrl && frame.url() != currUrl) {
        page.goto(nextUrl, { waitUntil: 'domcontentloaded', timeout: 0});
        i++;
      }
    }
  });

})();




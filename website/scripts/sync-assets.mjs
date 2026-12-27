import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const repoAssetsDir = path.resolve(__dirname, '../../docs/assets');
const publicAssetsDir = path.resolve(__dirname, '../public/assets');

fs.mkdirSync(publicAssetsDir, { recursive: true });

const filesToCopy = [
  'icon.png',
  'screenshot_library.png',
  'screenshot_albums.png',
  'screenshot_now_playing.png',
  'screenshot_queue.png',
  'screenshot_supporter.png',
];

for (const file of filesToCopy) {
  const src = path.join(repoAssetsDir, file);
  const dest = path.join(publicAssetsDir, file);
  if (fs.existsSync(src)) {
    fs.copyFileSync(src, dest);
  }
}

const featureSrc = path.join(repoAssetsDir, 'playstore/feature_graphic.png');
if (fs.existsSync(featureSrc)) {
  fs.copyFileSync(featureSrc, path.join(publicAssetsDir, 'feature_graphic.png'));
}

console.log('Synced docs/assets into website/public/assets');

const fs = require('node:fs')
fs.mkdirSync('dist', {recursive:true})
for (const file of ['index.html','poses.js','sprite.js','play.js']) {
  fs.copyFileSync(file,'dist/'+file)
}

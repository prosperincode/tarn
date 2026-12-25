'use strict';
/* A key belongs to its board for ever: what a player found is kept under it. data/keys.json holds every key there has ever been with the
   stones and pieces of its board. make_data.js adds new ones and refuses a key that has got another board; tests/boards.js holds the path
   to it. The answer, the sentence and the place in the list may change, because nothing a player keeps depends on them. */
const face = ({ w, h, c, root = -1, white = -1, ring = -1, rock = [] }) => [w + 'x' + h, c.join(''), root, white, ring, [...rock].sort((a, b) => a - b).join(' ')].join(';');
/* keys that do not have the board they were given */
const wrong = (known, list) => list.filter((e) => known[e.key] && known[e.key] !== face(e.board)).map((e) => e.key);
module.exports = { face, wrong };

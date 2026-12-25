'use strict';
/* The path, in the order in which it is played, one board per line.
   key: the name of the board for ever. What a player finds is kept under it, so a key is never given to another board and never changes.
     A board can be put in, taken out or moved without touching the others. Nothing may read the place of a board from its key.
   shore: the part of the path it belongs to. 9: boards of the first path, until better ones take their place.
   for: what the board is for, in one sentence. For whoever chooses boards. It is never shown.
   After a change run tools/make_data.js, which copies the list for other languages, and then the tools it names. */
// prettier-ignore
const TARN_PATH = [
  {"key":"p101","shore":1,"for":"One move of one place, then one of two. It cannot go wrong.","board":{"w":3,"h":1,"c":[1,1,1],"sol":[[1,2],[0,0]],"ends":3}},
  {"key":"p102","shore":1,"for":"A pile of two is already standing, and the first move goes two places.","board":{"w":4,"h":3,"c":[0,0,0,2,0,0,0,0,1,0,0,1],"sol":[[3,1],[11,2]],"ends":1}},
  {"key":"p103","shore":1,"for":"The pile you land on is the next one to move, and goes one place further each time.","board":{"w":5,"h":1,"c":[1,1,1,1,1],"sol":[[2,0],[3,2],[1,0],[4,2]],"ends":5}},
  {"key":"p104","shore":1,"for":"The first board that is easily lost, in few moves, so that it is easy to see why.","board":{"w":4,"h":3,"c":[0,0,1,1,0,0,0,0,1,1,0,1],"sol":[[2,0],[3,1],[11,2],[9,2]],"ends":2}},
  {"key":"p105","shore":1,"for":"A tall pile can be too tall to go anywhere.","board":{"w":4,"h":2,"c":[0,0,0,1,1,1,1,2],"sol":[[3,1],[7,2],[5,0],[6,2]],"ends":2}},
  {"key":"p106","shore":1,"for":"Two rows: a way that turns the corner between them.","board":{"w":5,"h":2,"c":[0,1,0,0,1,1,1,0,1,1],"sol":[[1,1],[6,0],[8,2],[5,0],[4,1]],"ends":2}},
  {"key":"p107","shore":1,"for":"A rest. Several ways, and the cairn can come to stand in many places.","board":{"w":3,"h":4,"c":[1,1,1,0,0,0,0,0,0,1,1,1],"sol":[[1,0],[2,2],[0,1],[10,0],[11,2]],"ends":6}},
  {"key":"p108","shore":1,"for":"Leave a stone behind on purpose, to land on later.","board":{"w":5,"h":3,"c":[0,0,0,0,2,0,0,0,0,0,1,1,1,1,1],"sol":[[4,1],[12,2],[11,0],[13,2],[10,0]],"ends":3}},
  {"key":"p109","shore":1,"for":"A long first move, and a longer one after it.","board":{"w":5,"h":4,"c":[1,1,1,0,1,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0],"sol":[[15,3],[0,0],[1,0],[2,0]],"ends":1}},
  {"key":"p110","shore":1,"for":"Choose which pile to grow: the one that is tall already has to wait where it stands.","board":{"w":4,"h":4,"c":[0,0,0,1,0,0,0,1,0,0,0,1,1,1,1,2],"sol":[[7,1],[11,3],[3,1],[13,0],[14,2],[12,0]],"ends":1}},
  {"key":"p901","shore":9,"for":"A stop-gap: old board 5.","board":{"w":4,"h":3,"c":[1,1,1,1,0,0,0,0,0,1,1,0],"sol":[[9,0],[10,3],[3,2],[1,2],[0,0]],"ends":1,"root":2}},
  {"key":"p902","shore":9,"for":"A stop-gap: old board 6.","board":{"w":5,"h":5,"c":[0,1,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,0,0],"sol":[[4,2],[20,0],[22,2],[3,2],[2,2],[1,1]],"ends":1,"root":21}},
  {"key":"p903","shore":9,"for":"A stop-gap: old board 7.","board":{"w":5,"h":3,"c":[1,1,1,1,1,0,0,0,0,0,0,1,1,0,0],"sol":[[12,2],[11,3],[0,0],[2,2],[4,2],[3,2]],"ends":3}},
  {"key":"p905","shore":9,"for":"A stop-gap: old board 9.","board":{"w":5,"h":3,"c":[1,1,0,1,1,0,0,0,0,0,1,1,1,1,0],"sol":[[1,2],[12,2],[0,1],[11,0],[4,2],[10,0],[3,1]],"ends":4,"rock":[]}},
  {"key":"p906","shore":9,"for":"A stop-gap: old board 10.","board":{"w":5,"h":5,"c":[1,1,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,1,1,1],"sol":[[3,2],[2,2],[1,2],[24,2],[22,0],[23,2],[0,1]],"ends":2,"white":1}},
  {"key":"p907","shore":9,"for":"A stop-gap: old board 11.","board":{"w":5,"h":3,"c":[1,1,1,1,1,0,0,1,1,0,1,1,0,0,0],"sol":[[7,3],[1,2],[4,2],[11,2],[10,3],[8,3],[3,2],[2,2]],"ends":2,"white":7}},
  {"key":"p908","shore":9,"for":"A stop-gap: old board 12.","board":{"w":5,"h":3,"c":[1,0,0,0,1,1,1,1,1,1,1,0,0,0,0],"sol":[[10,3],[0,1],[8,2],[7,0],[6,2],[4,1],[5,0]],"ends":2}},
  {"key":"p909","shore":9,"for":"A stop-gap: old board 13.","board":{"w":5,"h":3,"c":[1,1,0,0,0,1,0,0,0,1,1,1,1,1,1],"sol":[[1,2],[13,2],[9,1],[12,0],[11,2],[5,1],[14,2],[0,1]],"ends":1,"ring":10}},
  {"key":"p910","shore":9,"for":"A stop-gap: old board 14.","board":{"w":5,"h":6,"c":[1,1,0,0,0,0,0,0,0,0,1,1,1,1,1,0,0,0,0,0,0,0,0,0,0,1,0,1,1,0],"sol":[[28,2],[27,2],[25,3],[1,2],[12,0],[11,2],[14,2],[13,2],[0,1]],"ends":1,"ring":10,"rock":[17,8,6]}},
  {"key":"p911","shore":9,"for":"A stop-gap: old board 15.","board":{"w":5,"h":6,"c":[1,1,1,1,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1],"sol":[[29,2],[25,0],[0,0],[8,3],[1,0],[26,0],[2,0],[27,0],[3,1]],"ends":4,"white":2,"rock":[7,20,14]}},
  {"key":"p912","shore":9,"for":"A stop-gap: old board 16.","board":{"w":5,"h":4,"c":[1,1,1,1,1,0,0,0,0,0,1,0,0,1,1,1,0,1,1,1],"sol":[[19,2],[14,2],[15,3],[17,0],[4,2],[10,3],[18,3],[13,3],[2,2],[0,0],[1,0]],"ends":1,"white":2,"ring":3,"rock":[6,9]}},
];

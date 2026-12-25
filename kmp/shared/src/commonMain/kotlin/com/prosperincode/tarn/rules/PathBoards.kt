package com.prosperincode.tarn.rules

/* Made from game/js/levels.js by tools/make_data.js. Change it there, then run that. */
val PATH: List<PathBoard> = listOf(
    /* One move of one place, then one of two. It cannot go wrong. */
    path("p101", 1, 3, 1, listOf(1, 1, 1), "12 00", ends = 3),
    /* A pile of two is already standing, and the first move goes two places. */
    path("p102", 1, 4, 3, listOf(0, 0, 0, 2, 0, 0, 0, 0, 1, 0, 0, 1), "31 112", ends = 1),
    /* The pile you land on is the next one to move, and goes one place further each time. */
    path("p103", 1, 5, 1, listOf(1, 1, 1, 1, 1), "20 32 10 42", ends = 5),
    /* The first board that is easily lost, in few moves, so that it is easy to see why. */
    path("p104", 1, 4, 3, listOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 0, 1), "20 31 112 92", ends = 2),
    /* A tall pile can be too tall to go anywhere. */
    path("p105", 1, 4, 2, listOf(0, 0, 0, 1, 1, 1, 1, 2), "31 72 50 62", ends = 2),
    /* Two rows: a way that turns the corner between them. */
    path("p106", 1, 5, 2, listOf(0, 1, 0, 0, 1, 1, 1, 0, 1, 1), "11 60 82 50 41", ends = 2),
    /* A rest. Several ways, and the cairn can come to stand in many places. */
    path("p107", 1, 3, 4, listOf(1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1), "10 22 01 100 112", ends = 6),
    /* Leave a stone behind on purpose, to land on later. */
    path("p108", 1, 5, 3, listOf(0, 0, 0, 0, 2, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1), "41 122 110 132 100", ends = 3),
    /* A long first move, and a longer one after it. */
    path("p109", 1, 5, 4, listOf(1, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 0, 0), "153 00 10 20", ends = 1),
    /* Choose which pile to grow: the one that is tall already has to wait where it stands. */
    path("p110", 1, 4, 4, listOf(0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 2), "71 113 31 130 142 120", ends = 1),
    /* Moss: a pile that never moves. The others come to it, and nothing can go wrong. */
    path("p201", 2, 5, 3, listOf(0, 0, 0, 1, 0, 2, 1, 0, 1, 1, 0, 0, 0, 1, 0), "31 62 50 92 133", ends = 1, root = 8),
    /* Three single stones make a pile of the right height to reach the moss. */
    path("p202", 2, 3, 6, listOf(0, 2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1), "11 150 172 163", ends = 1, root = 7),
    /* No pile reaches the moss at first. Two of them have to grow to three. */
    path("p203", 2, 4, 4, listOf(1, 0, 0, 1, 0, 0, 0, 2, 1, 0, 0, 0, 1, 0, 0, 1), "71 153 123 83 00", ends = 1, root = 3),
    /* The row gathers into a pile of four at its far end, and skips home in one go. */
    path("p204", 2, 5, 3, listOf(1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0), "01 70 82 60 92 103", ends = 1, root = 5),
    /* A pile of three goes to the moss at once. The pairs above and below have to become twos first. */
    path("p205", 2, 4, 5, listOf(1, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 3, 0, 0, 0, 0, 1, 1, 0, 0), "112 12 01 172 163", ends = 1, root = 8),
    /* A cross that must be folded into one pile of four, right in line with the moss. */
    path("p206", 2, 3, 6, listOf(0, 1, 0, 1, 1, 1, 0, 1, 0, 0, 0, 0, 0, 2, 0, 0, 1, 0), "133 71 11 30 52 41", ends = 1, root = 16),
    /* A rest. The pile at the far end grows to four and goes home in one long skip. */
    path("p207", 2, 5, 3, listOf(0, 0, 0, 0, 1, 1, 2, 0, 1, 2, 0, 0, 0, 0, 1), "60 82 41 143 92", ends = 1, root = 5),
    /* Grow a pile of four at the far end, and leave behind what has to follow it. */
    path("p208", 2, 3, 5, listOf(1, 2, 1, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0), "00 22 11 71 103 41", ends = 1, root = 13),
    /* Every skip goes further than one place, and must stop where the next can start. */
    path("p209", 2, 3, 5, listOf(0, 0, 1, 2, 0, 1, 0, 0, 0, 2, 0, 1, 0, 0, 1), "30 51 143 90 113", ends = 1, root = 2),
    /* Bring everything to the moss at the right heights. The last skip is five places long. */
    path("p210", 2, 3, 6, listOf(0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 1, 2, 1, 0, 1, 0), "41 103 71 120 142 133 11", ends = 1, root = 16),
    /* A spire closes the obvious skip: the pile of three would land on a stone, and may not. */
    path("p301", 3, 4, 4, listOf(1, 0, 0, 3, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1), "31 01 41 120 140", ends = 1, rock = listOf(1)),
    /* A spire stops the pile of two. It goes up instead, and then across the whole board in one skip. */
    path("p302", 3, 5, 4, listOf(2, 0, 0, 0, 1, 0, 0, 0, 0, 0, 2, 0, 1, 0, 0, 0, 0, 1, 0, 1), "103 00 121 170 193", ends = 2, rock = listOf(11)),
    /* A pile that grows on every landing and goes round the spire. */
    path("p303", 3, 3, 5, listOf(0, 0, 1, 0, 0, 0, 1, 0, 2, 1, 0, 1, 0, 0, 1), "81 61 90 113 21", ends = 2, rock = listOf(7)),
    /* Two piles of two, one of them with the way across closed. Nearly every skip is a long one. */
    path("p304", 3, 4, 4, listOf(1, 0, 2, 0, 2, 0, 1, 1, 0, 0, 0, 0, 1, 0, 0, 1), "22 01 41 60 71 152", ends = 1, rock = listOf(5)),
    /* The first board with two spires. One pile of two goes down, and the rest gathers and follows it. */
    path("p305", 3, 4, 4, listOf(0, 1, 0, 1, 0, 1, 0, 2, 0, 0, 0, 0, 1, 1, 0, 2), "71 53 10 31 120 130", ends = 1, rock = listOf(6, 9)),
    /* A long tail of single stones at one side, and a pile of two whose way down is closed by a spire. */
    path("p306", 3, 3, 6, listOf(1, 0, 2, 0, 0, 0, 1, 0, 1, 1, 0, 1, 1, 0, 0, 1, 0, 0), "22 01 61 81 112 121 153", ends = 1, rock = listOf(5, 7)),
    /* A rest. The same on both sides, with the spire in the middle. */
    path("p307", 3, 5, 4, listOf(1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1), "101 141 162 153 00 180 193", ends = 2, rock = listOf(17)),
    /* A spire closes the way down, so the pile of two can go only one way at first. */
    path("p308", 3, 4, 3, listOf(1, 2, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1), "10 71 113 92 83 00", ends = 1, rock = listOf(5, 10)),
    /* A spire closes the way across. The pile of two goes up, and the far side has to come round to it. */
    path("p309", 3, 3, 4, listOf(1, 1, 1, 1, 0, 0, 2, 0, 1, 1, 0, 1), "63 10 22 33 81 112 93", ends = 1, rock = listOf(5, 7)),
    /* Two spires, many first moves, and few ways that lead home. */
    path("p310", 3, 4, 3, listOf(1, 1, 1, 1, 0, 0, 0, 1, 2, 0, 1, 1), "83 00 22 10 73 100 113", ends = 1, rock = listOf(6, 9)),
    /* The quartz has to go first, because nothing may land on it. Then it gathers the whole board, one place further each time. */
    path("p401", 4, 4, 5, listOf(3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1), "182 170 192 163", ends = 1, white = 18),
    /* The pile in the corner grows, comes down and crosses the bottom row. The quartz steps down in time and follows. */
    path("p402", 4, 5, 4, listOf(0, 0, 0, 0, 2, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 1, 0, 1), "93 41 192 121 172", ends = 1, white = 12),
    /* The same on both sides. The quartz comes up into the row when the right half has gathered. */
    path("p403", 4, 5, 2, listOf(1, 2, 1, 2, 1, 0, 0, 1, 0, 0), "10 42 73 22 00", ends = 2, white = 7),
    /* A tail of single stones under a row. The quartz goes down and up through it, and takes the pile at the top last. */
    path("p404", 4, 3, 5, listOf(1, 3, 1, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0), "00 22 71 103 41 133", ends = 1, white = 7),
    /* Two columns that work on their own. The quartz walks up and down the right one, and crosses at the end. */
    path("p405", 4, 5, 4, listOf(1, 0, 0, 0, 1, 2, 0, 0, 0, 1, 2, 0, 0, 0, 1, 1, 0, 0, 0, 1), "51 103 01 91 143 41 192", ends = 2, white = 9),
    /* A rest. Every first move is a good one, and the cairn can end in two places. */
    path("p406", 4, 3, 4, listOf(2, 1, 2, 0, 0, 0, 0, 0, 0, 1, 1, 1), "00 10 102 90 113", ends = 2, white = 10),
    /* Keep the quartz free: its pile waits at the end of the row and moves only once, when all the rest is one pile. */
    path("p407", 4, 5, 3, listOf(0, 0, 1, 0, 0, 1, 1, 2, 1, 2, 0, 0, 1, 0, 0), "21 62 50 82 123 92", ends = 1, white = 9),
    /* A spire closes the way across. One pile of two goes up and comes back down taller, and the quartz takes the last step of one place. */
    path("p408", 4, 3, 4, listOf(1, 0, 0, 0, 0, 0, 2, 0, 1, 2, 1, 1), "63 01 81 112 102", ends = 1, rock = listOf(7), white = 10),
    /* A spire stands beside the quartz. Everything else has to gather two places away from it. */
    path("p409", 4, 4, 4, listOf(0, 0, 0, 1, 1, 2, 0, 1, 0, 0, 0, 1, 1, 1, 0, 2), "50 31 113 132 123 40 153", ends = 1, rock = listOf(14), white = 15),
    /* Two spires, and a quartz pile in the top row that has to be left alone until the end. */
    path("p410", 4, 4, 3, listOf(2, 1, 2, 1, 1, 0, 0, 0, 1, 0, 1, 1), "12 41 83 100 113 32 22", ends = 1, rock = listOf(6, 9), white = 2),
    /* The ring: the cairn has to stand there. It is easy to build one, and just as easy to build it at the wrong end. */
    path("p501", 5, 3, 5, listOf(1, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 1), "00 22 120 142 133", ends = 1, ring = 1),
    /* Two piles of three, four places apart. The far one grows by one and skips home to the ring. */
    path("p502", 5, 5, 2, listOf(3, 0, 1, 0, 3, 1, 0, 1, 0, 1), "53 73 22 93 42", ends = 1, ring = 0),
    /* Four places where a cairn could stand, and one of them is the ring. Each side gathers by itself, then the right one crosses. */
    path("p503", 5, 5, 4, listOf(1, 0, 0, 0, 1, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2), "153 193 01 41 92", ends = 1, ring = 5),
    /* It is easier to build a cairn here than to build it in the ring. The last pile comes home from the far end. */
    path("p504", 5, 5, 3, listOf(0, 1, 0, 0, 0, 1, 1, 2, 0, 1, 0, 1, 0, 0, 0), "72 11 113 60 92", ends = 1, ring = 5),
    /* The ring is in a corner, and the cairn could stand in four places. Nearly every skip is a long one. */
    path("p505", 5, 4, 5, listOf(1, 1, 1, 1, 0, 0, 0, 0, 2, 0, 0, 2, 0, 0, 0, 0, 1, 0, 0, 1), "83 111 192 163 22 10 32", ends = 1, ring = 0),
    /* A rest. Every first move is a good one, and one of the two places to end is the ring. */
    path("p506", 5, 5, 2, listOf(2, 1, 0, 1, 2, 1, 0, 0, 0, 1), "12 30 53 93 42", ends = 1, ring = 0),
    /* A spire closes the way across for the pile of two. The pile of three goes to the ring first, and the rest comes after. */
    path("p507", 5, 5, 4, listOf(1, 0, 1, 3, 1, 0, 0, 1, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1), "32 91 193 42 73 22", ends = 1, rock = listOf(8), ring = 0),
    /* The ring and the quartz at the two ends of one row. Fill the ring first, then the quartz crosses. */
    path("p508", 5, 3, 6, listOf(2, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1), "153 173 142 123 22", ends = 1, white = 2, ring = 0),
    /* The long way round: a spire closes the top row, and the cairn has to stand in the far corner below. */
    path("p509", 5, 5, 4, listOf(1, 0, 2, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1), "22 01 91 143 41 192 160 172", ends = 1, rock = listOf(3), ring = 15),
    /* Spire, quartz and ring together, with twelve stones: the left side gathers in the ring, the right side comes after it, and the quartz crosses last. */
    path("p510", 5, 5, 5, listOf(2, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 2, 0, 1, 0, 1, 1, 0, 0, 0, 0), "153 51 203 32 121 170 193 42 22", ends = 1, rock = listOf(7), white = 3, ring = 0),
)

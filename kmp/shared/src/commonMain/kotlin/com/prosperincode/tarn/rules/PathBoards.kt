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
    /* A stop-gap: old board 5. */
    path("p901", 9, 4, 3, listOf(1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0), "90 103 32 12 00", ends = 1, root = 2),
    /* A stop-gap: old board 6. */
    path("p902", 9, 5, 5, listOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0), "42 200 222 32 22 11", ends = 1, root = 21),
    /* A stop-gap: old board 7. */
    path("p903", 9, 5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0), "122 113 00 22 42 32", ends = 3),
    /* A stop-gap: old board 9. */
    path("p905", 9, 5, 3, listOf(1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0), "12 122 01 110 42 100 31", ends = 4, rock = listOf()),
    /* A stop-gap: old board 10. */
    path("p906", 9, 5, 5, listOf(1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1), "32 22 12 242 220 232 01", ends = 2, white = 1),
    /* A stop-gap: old board 11. */
    path("p907", 9, 5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0), "73 12 42 112 103 83 32 22", ends = 2, white = 7),
    /* A stop-gap: old board 12. */
    path("p908", 9, 5, 3, listOf(1, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0), "103 01 82 70 62 41 50", ends = 2),
    /* A stop-gap: old board 13. */
    path("p909", 9, 5, 3, listOf(1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 1), "12 132 91 120 112 51 142 01", ends = 1, ring = 10),
    /* A stop-gap: old board 14. */
    path("p910", 9, 5, 6, listOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0), "282 272 253 12 120 112 142 132 01", ends = 1, rock = listOf(17, 8, 6), ring = 10),
    /* A stop-gap: old board 15. */
    path("p911", 9, 5, 6, listOf(1, 1, 1, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1), "292 250 00 83 10 260 20 270 31", ends = 4, rock = listOf(7, 20, 14), white = 2),
    /* A stop-gap: old board 16. */
    path("p912", 9, 5, 4, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 1, 1, 0, 1, 1, 1), "192 142 153 170 42 103 183 133 22 00 10", ends = 1, rock = listOf(6, 9), white = 2, ring = 3),
)

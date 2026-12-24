package com.prosperincode.tarn.rules

private fun path(w: Int, h: Int, stones: List<Int>, sol: String, ends: Int, rock: List<Int> = emptyList(), root: Int = -1, white: Int = -1, ring: Int = -1) =
    Board(w, h, stones, sol.split(' ').map { Move(it.dropLast(1).toInt(), it.last().digitToInt()) }, rock, root, white, ring, ends)

/** The 16 path boards, `p0` to `p15`. A test holds them to data/levels.json. Answers are written as cell then direction: "102" is cell 10 going left. */
val PATH_BOARDS: List<Board> = listOf(
    path(3, 1, listOf(1, 1, 1), "00 22", ends = 3),
    path(4, 1, listOf(1, 1, 1, 1), "22 10 32", ends = 4),
    path(4, 2, listOf(1, 1, 1, 1, 1, 0, 0, 0), "43 32 00 10", ends = 3),
    path(4, 3, listOf(0, 0, 1, 1, 0, 0, 0, 0, 1, 1, 1, 1), "100 20 31 80 90", ends = 3),
    path(4, 3, listOf(1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0), "90 103 32 12 00", ends = 1, root = 2),
    path(5, 5, listOf(0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0), "42 200 222 32 22 11", ends = 1, root = 21),
    path(5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0), "122 113 00 22 42 32", ends = 3),
    path(5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0), "00 20 10 120 42 133", ends = 3, rock = listOf(6)),
    path(5, 3, listOf(1, 1, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0), "12 122 01 110 42 100 31", ends = 4),
    path(5, 5, listOf(1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1), "32 22 12 242 220 232 01", ends = 2, white = 1),
    path(5, 3, listOf(1, 1, 1, 1, 1, 0, 0, 1, 1, 0, 1, 1, 0, 0, 0), "73 12 42 112 103 83 32 22", ends = 2, white = 7),
    path(5, 3, listOf(1, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0), "103 01 82 70 62 41 50", ends = 2),
    path(5, 3, listOf(1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 1), "12 132 91 120 112 51 142 01", ends = 1, ring = 10),
    path(5, 6, listOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0), "282 272 253 12 120 112 142 132 01", ends = 1, rock = listOf(17, 8, 6), ring = 10),
    path(5, 6, listOf(1, 1, 1, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1), "292 250 00 83 10 260 20 270 31", ends = 4, rock = listOf(7, 20, 14), white = 2),
    path(5, 4, listOf(1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0, 1, 1, 1, 0, 1, 1, 1), "192 142 153 170 42 103 183 133 22 00 10", ends = 1, rock = listOf(6, 9), white = 2, ring = 3),
)

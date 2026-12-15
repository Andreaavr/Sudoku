package com.sudoku.rules;

import com.sudoku.model.Position;
import com.sudoku.model.ReadableBoard;
import com.sudoku.model.SudokuBoard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reglas clásicas: sin repetir números en la misma fila, columna ni caja 3x3. */
public final class ClassicSudokuRules implements SudokuRules {
    private static final int N = SudokuBoard.SIZE;
    private static final int B = SudokuBoard.BOX;

    @Override
    public Set<Position> findConflicts(ReadableBoard board) {
        Set<Position> conflicts = new HashSet<>();
        for (List<Position> group : allGroups()) {
            markDuplicates(board, group, conflicts);
        }
        return conflicts;
    }

    @Override
    public boolean isSolved(ReadableBoard board) {
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (board.isEmpty(r, c)) {
                    return false;
                }
            }
        }
        return findConflicts(board).isEmpty();
    }

    private void markDuplicates(ReadableBoard board, List<Position> group, Set<Position> out) {
        List<List<Position>> byValue = new ArrayList<>();
        for (int v = 0; v <= N; v++) {
            byValue.add(new ArrayList<>());
        }
        for (Position p : group) {
            int v = board.get(p.row(), p.col());
            if (v != ReadableBoard.EMPTY) {
                byValue.get(v).add(p);
            }
        }
        for (List<Position> same : byValue) {
            if (same.size() > 1) {
                out.addAll(same);
            }
        }
    }

    private List<List<Position>> allGroups() {
        List<List<Position>> groups = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            List<Position> row = new ArrayList<>();
            List<Position> col = new ArrayList<>();
            for (int j = 0; j < N; j++) {
                row.add(new Position(i, j));
                col.add(new Position(j, i));
            }
            groups.add(row);
            groups.add(col);
        }
        for (int br = 0; br < N; br += B) {
            for (int bc = 0; bc < N; bc += B) {
                List<Position> box = new ArrayList<>();
                for (int r = br; r < br + B; r++) {
                    for (int c = bc; c < bc + B; c++) {
                        box.add(new Position(r, c));
                    }
                }
                groups.add(box);
            }
        }
        return groups;
    }
}

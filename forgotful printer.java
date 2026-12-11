import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    static class CharNode {
        char ch;
        boolean isProtected;

        CharNode(char ch, boolean isProtected) {
            this.ch = ch;
            this.isProtected = isProtected;
        }
    }

    static class DeletedEntry {
        int index;
        CharNode node;

        DeletedEntry(int index, CharNode node) {
            this.index = index;
            this.node = node;
        }
    }

    static class UndoAction {
        int type;
        int targetIdx;
        List<DeletedEntry> restoredList;
        List<UndoAction> subActions;

        UndoAction(int type) {
            this.type = type;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = br.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }

        int n = Integer.parseInt(firstLine.trim());

        List<List<CharNode>> segments = new ArrayList<>();
        List<List<Integer>> unprotected = new ArrayList<>();
        List<UndoAction> history = new ArrayList<>();

        segments.add(new ArrayList<>());
        unprotected.add(new ArrayList<>());

        for (int i = 0; i < n; i++) {
            String line = br.readLine();
            if (line == null) break;
            StringTokenizer st = new StringTokenizer(line);
            if (!st.hasMoreTokens()) continue;

            String cmd = st.nextToken();

            if (cmd.equals("PRINT")) {
                char c = st.nextToken().charAt(0);
                if (c == '#') {
                    segments.add(new ArrayList<>());
                    unprotected.add(new ArrayList<>());
                    history.add(new UndoAction(1));
                } else if (c == '~') {
                    List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                    if (!curUnprot.isEmpty()) {
                        List<CharNode> curSeg = segments.get(segments.size() - 1);
                        int idx = curUnprot.remove(curUnprot.size() - 1);
                        CharNode removed = curSeg.get(idx);
                        curSeg.set(idx, null);

                        UndoAction act = new UndoAction(3);
                        act.restoredList = new ArrayList<>();
                        act.restoredList.add(new DeletedEntry(idx, removed));
                        history.add(act);
                    }
                } else if (Character.isLowerCase(c)) {
                    List<CharNode> curSeg = segments.get(segments.size() - 1);
                    List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                    int idx = curSeg.size();
                    curSeg.add(new CharNode(c, false));
                    curUnprot.add(idx);
                    history.add(new UndoAction(2));
                } else if (Character.isUpperCase(c)) {
                    List<CharNode> curSeg = segments.get(segments.size() - 1);
                    List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                    UndoAction compound = new UndoAction(5);
                    compound.subActions = new ArrayList<>();

                    if (!curUnprot.isEmpty()) {
                        int delIdx = curUnprot.remove(curUnprot.size() - 1);
                        CharNode removed = curSeg.get(delIdx);
                        curSeg.set(delIdx, null);

                        UndoAction restoreAct = new UndoAction(3);
                        restoreAct.restoredList = new ArrayList<>();
                        restoreAct.restoredList.add(new DeletedEntry(delIdx, removed));
                        compound.subActions.add(restoreAct);
                    }

                    int newIdx = curSeg.size();
                    curSeg.add(new CharNode(c, false));
                    curUnprot.add(newIdx);
                    compound.subActions.add(new UndoAction(2));
                    history.add(compound);
                }
            } else if (cmd.equals("BACKSPACE")) {
                List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                if (!curUnprot.isEmpty()) {
                    List<CharNode> curSeg = segments.get(segments.size() - 1);
                    int idx = curUnprot.remove(curUnprot.size() - 1);
                    CharNode removed = curSeg.get(idx);
                    curSeg.set(idx, null);

                    UndoAction act = new UndoAction(3);
                    act.restoredList = new ArrayList<>();
                    act.restoredList.add(new DeletedEntry(idx, removed));
                    history.add(act);
                }
            } else if (cmd.equals("LOCK")) {
                List<CharNode> curSeg = segments.get(segments.size() - 1);
                List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                int targetIdx = -1;

                for (int j = curSeg.size() - 1; j >= 0; j--) {
                    if (curSeg.get(j) != null) {
                        targetIdx = j;
                        break;
                    }
                }

                if (targetIdx != -1) {
                    CharNode node = curSeg.get(targetIdx);
                    if (!node.isProtected) {
                        node.isProtected = true;
                        curUnprot.remove(curUnprot.size() - 1);
                    } else {
                        node.isProtected = false;
                        curUnprot.add(targetIdx);
                    }
                    UndoAction act = new UndoAction(4);
                    act.targetIdx = targetIdx;
                    history.add(act);
                }
            } else if (cmd.equals("ERASE")) {
                int k = Integer.parseInt(st.nextToken());
                List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
                if (!curUnprot.isEmpty()) {
                    List<CharNode> curSeg = segments.get(segments.size() - 1);
                    List<DeletedEntry> deleted = new ArrayList<>();
                    int count = Math.min(k, curUnprot.size());

                    for (int j = 0; j < count; j++) {
                        int idx = curUnprot.remove(curUnprot.size() - 1);
                        deleted.add(new DeletedEntry(idx, curSeg.get(idx)));
                        curSeg.set(idx, null);
                    }

                    UndoAction act = new UndoAction(3);
                    act.restoredList = deleted;
                    history.add(act);
                }
            } else if (cmd.equals("UNDO")) {
                if (!history.isEmpty()) {
                    UndoAction op = history.remove(history.size() - 1);
                    if (op.type == 5) {
                        for (int j = op.subActions.size() - 1; j >= 0; j--) {
                            applyUndo(op.subActions.get(j), segments, unprotected);
                        }
                    } else {
                        applyUndo(op, segments, unprotected);
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (List<CharNode> seg : segments) {
            for (CharNode node : seg) {
                if (node != null) {
                    sb.append(node.ch);
                }
            }
        }
        System.out.println(sb.toString());
    }

    private static void applyUndo(UndoAction action, List<List<CharNode>> segments, List<List<Integer>> unprotected) {
        if (action.type == 1) {
            segments.remove(segments.size() - 1);
            unprotected.remove(unprotected.size() - 1);
        } else if (action.type == 2) {
            List<CharNode> curSeg = segments.get(segments.size() - 1);
            List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
            curSeg.remove(curSeg.size() - 1);
            curUnprot.remove(curUnprot.size() - 1);
        } else if (action.type == 3) {
            List<CharNode> curSeg = segments.get(segments.size() - 1);
            List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
            for (int i = action.restoredList.size() - 1; i >= 0; i--) {
                DeletedEntry entry = action.restoredList.get(i);
                curSeg.set(entry.index, entry.node);
                curUnprot.add(entry.index);
            }
        } else if (action.type == 4) {
            List<CharNode> curSeg = segments.get(segments.size() - 1);
            List<Integer> curUnprot = unprotected.get(unprotected.size() - 1);
            CharNode node = curSeg.get(action.targetIdx);
            if (node.isProtected) {
                node.isProtected = false;
                curUnprot.add(action.targetIdx);
            } else {
                node.isProtected = true;
                curUnprot.remove(curUnprot.size() - 1);
            }
        }
    }
}

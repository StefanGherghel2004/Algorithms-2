import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.Stack;

// directie utilizata pentru parcurgere vecini
enum Direction {
	UP, DOWN, LEFT, RIGHT
}

// reprezentare a coordonatelor unei patratele 
class Cell {
	int x;
	int y;

	public Cell(int x, int y) {
		this.x = x;
		this.y = y;
	}

	// metoda ce gestioneaza modificarea coordonatelor pe baza directiei
	public Cell handleDirection(Direction dir) {
		switch (dir) {
			case UP:
				return new Cell(x - 1, y);
			case DOWN:
				return new Cell(x + 1, y);
			case LEFT:
				return new Cell(x, y - 1);
			case RIGHT:
				return new Cell(x, y + 1);
			default:
				return null;
		}
	}


}

public class P2 {

	static class Task {
		public static final String INPUT_FILE = "p2.in";
		public static final String OUTPUT_FILE = "p2.out";

		int N, M, K;
		int[][] mat;
		boolean[][] visited;

		public void solve() {
			readInput();
			writeOutput(getResult());
		}

		private void readInput() {
			try (Scanner sc = new Scanner(new File(INPUT_FILE))) {
				N = sc.nextInt();
				M = sc.nextInt();
				K = sc.nextInt();

				mat = new int[N][M];
				for (int i = 0; i < N; i++) {
					for (int j = 0; j < M; j++) {
						mat[i][j] = sc.nextInt();
					}
				}
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

		private void writeOutput(int area) {
			try (PrintWriter pw = new PrintWriter(new File(OUTPUT_FILE))) {
				pw.println(area);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

		private int getResult() {
			int maxArea = 0;

			// iteram prin fiecare patratica, facem o parcurgere si actualizam
			// aria maxima determinata
			for (int i = 0; i < N; i++) {
				for (int j = 0; j < M; j++) {
					int area = componentExploration(new Cell(i, j));
					maxArea = Math.max(maxArea, area);
				}
			}
			return maxArea;
		}

		private int componentExploration(Cell cell) {
			// dam "clean" la matricea booleana de vizite pentru o noua
			// parcurgere
			visited = new boolean[N][M];
			Stack<Cell> stack = new Stack<>();

			stack.push(cell);
			visited[cell.x][cell.y] = true;
			// counter ce reprezinta aria componentei conectate (numarul de
			// patratele din ea)
			int cnt = 1;

			// efectuarea parcurgerii DFS
			while (!stack.isEmpty()) {
				Cell currentCell = stack.pop();

				// pentru fiecare celula vecina verificam daca este un candidat
				// pentru componenta pe care o determinam curent
				for (Direction dir : Direction.values()) {
					Cell neighCell = currentCell.handleDirection(dir);

					if (isValid(neighCell) && !isVisited(neighCell)) {
						cnt = addToArea(neighCell, cell,stack, cnt);
					}
				}
			}

			return cnt;
		}

		public boolean isVisited(Cell cell) {
			return visited[cell.x][cell.y];
		}

		// verifica daca coordonatele sunt valide pentru matricea data
		public boolean isValid(Cell cell) {
			return cell.x >= 0 && cell.x < N && cell.y >= 0 && cell.y < M;
		}

		// functie ce verifica daca o patratica poate sa fie grupata in
		// componenta curenta pe baza valorii pivotului
		public int addToArea(Cell newCell, Cell original, Stack<Cell> stack, int cnt) {
			int val = mat[newCell.x][newCell.y];
			int originalVal = mat[original.x][original.y];

			// conditia de a face parte din componenta
			if (val >= originalVal && val <= originalVal + K) {
				visited[newCell.x][newCell.y] = true;
				// punerea pe stiva pentru parcurgere ulterioara
				stack.push(newCell);
				// returneaza counter-ul incrementat
				return cnt + 1;
			}
			// nu incrementeaza in caz de nevaliditate a conditiei
			return cnt;
		}
	}

	public static void main(String[] args) {
		new Task().solve();
	}
}
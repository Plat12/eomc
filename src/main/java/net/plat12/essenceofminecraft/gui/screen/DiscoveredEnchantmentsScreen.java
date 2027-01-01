package net.plat12.essenceofminecraft.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jspecify.annotations.NonNull;

import java.util.*;

import static net.plat12.essenceofminecraft.gui.ModMenus.guiIdentifier;
import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public class DiscoveredEnchantmentsScreen extends Screen {
    public static final int SPRITE_SIDE = 16;

    private static final List<Identifier> ZERO_BOOK_SPRITES = List.of(
            guiIdentifier("background/chiseled_bookshelf_background_1")
    );
    private static final List<Identifier> THREE_BOOK_SPRITES = List.of(
            guiIdentifier("background/bookshelf_background_2"),
            guiIdentifier("background/bookshelf_background_3"),
            guiIdentifier("background/chiseled_bookshelf_background_3"),
            guiIdentifier("background/chiseled_bookshelf_background_4")
    );
    private static final List<Identifier> FOUR_BOOK_SPRITES = List.of(
            guiIdentifier("background/chiseled_bookshelf_background_5"),
            guiIdentifier("background/chiseled_bookshelf_background_6"),
            guiIdentifier("background/chiseled_bookshelf_background_7"),
            guiIdentifier("background/chiseled_bookshelf_background_8")
    );
    private static final List<Identifier> SIX_BOOK_SPRITES = List.of(
            guiIdentifier("background/bookshelf_background_1"),
            guiIdentifier("background/chiseled_bookshelf_background_2")
    );

    private static final int NODE_PADDING = 0;
    private static final int TEXT_PAD_H = 12;
    private static final int TEXT_PAD_V = 8;
    private static final float NODE_GAP = 4f;

    private static final float MIN_SCALE = 0.10f;
    private static final float MAX_SCALE = 2.25f;

    private static final int GRID_LINE_COLOR = 0xFFa09172;
    private static final int GRID_LINE_THICKNESS = 2;
    private static final int LINE_CORNER_EXTENSION = GRID_LINE_THICKNESS / 2;

    private static final int BACK_BUTTON_WIDTH = 80;
    private static final int BACK_BUTTON_HEIGHT = 20;
    private static final int BACK_BUTTON_MARGIN = 10;

    private static final int SEARCH_BOX_WIDTH = 100;
    private static final int SEARCH_BOX_HEIGHT = 20;
    private static final int SEARCH_BOX_MARGIN = 10;

    private static final float SETUP_SECONDS = 3.5f;
    private static final float SPAWN_DURATION = 0.8f;

    private static final int NODE_DEFAULT_COLOR = 0xFFFFFFFF;
    private static final int NODE_SELECTED_COLOR = 0xFFEEEEDD;
    private static final int NODE_INCOMPATIBLE_COLOR = 0xFFFF5555;
    private static final int CONNECTION_HIGHLIGHT_COLOR = 0xFFDD88FF;
    private static final int CONNECTION_INCOMPATIBLE_COLOR = 0xFFFF4444;
    private static final int LOW_OPACITY = 0x1A;

    private static final Identifier NODE_TEXTURE = guiIdentifier("enchantment_node");

    private static final int RED_AVOID_WEIGHT = 1000;
    private static final int EMPTY_CELL = -1;

    public final Map<Enchantment, Set<Item>> enchantmentsWithCompatibleItems;
    private final Screen previousScreen;
    private final Random random;
    private final List<EnchantmentNode> nodes;
    private final CustomEnchantingMenu menu;

    private Identifier[][] spriteGrid;
    private int gridWidth, gridHeight;
    private long startTime;
    private Integer selectedIndex;
    private EditBox searchBox;

    private int gridRows, gridCols;
    private float nodeScale = 1f;

    private List<IntList> adjacency;
    private boolean[][] sharesMatrix;
    private boolean[][] compatibleMatrix;

    private List<LongSet> purpleEdgesByIndex;
    private List<IntSet> purpleNodesByIndex;
    private List<LongSet> redEdgesByIndex;
    private List<IntSet> redNodesByIndex;

    private float fillFraction = 0f;

    protected DiscoveredEnchantmentsScreen(CustomEnchantingScreen previousScreen) {
        super(Component.empty());
        this.previousScreen = previousScreen;
        this.enchantmentsWithCompatibleItems = EnchantmentUtils.getEnchantmentsForDisplay(Minecraft.getInstance().player);
        this.random = new Random();
        this.nodes = new ArrayList<>();
        this.menu = previousScreen.getMenu();
    }

    private static float easeOutBack(float t) {
        float c1 = 1.70158f;
        return 1f + (c1 + 1f) * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    }

    private static int[] computeGridDims(int n) {
        if (n <= 1) return new int[]{1, 1};
        int m = n;
        while (true) {
            int best = 1;
            for (int d = (int) Math.sqrt(m); d >= 1; d--) {
                if (m % d == 0) {
                    best = d;
                    break;
                }
            }
            if (best > 1) return new int[]{best, m / best};
            m++;
        }
    }

    private static long edgeKey(int a, int b) {
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        return ((long) lo << 32) | (hi & 0xFFFFFFFFL);
    }

    private static void click() {
        SoundHelper.sound(SoundEvents.UI_BUTTON_CLICK).playForClient();
    }

    private int areaW() {
        return width - NODE_PADDING * 2;
    }

    private int areaH() {
        return height - NODE_PADDING * 2 - BACK_BUTTON_HEIGHT - BACK_BUTTON_MARGIN * 2;
    }

    @Override
    protected void init() {
        super.init();
        computeFillFraction();
        generateSpriteGrid();
        generateEnchantmentDiagram();
        startTime = System.currentTimeMillis();

        int bx = (width - BACK_BUTTON_WIDTH) / 2;
        int by = height - BACK_BUTTON_HEIGHT - BACK_BUTTON_MARGIN;
        addRenderableWidget(
                Button.builder(CommonComponents.GUI_BACK, b -> onBack())
                        .bounds(bx, by, BACK_BUTTON_WIDTH, BACK_BUTTON_HEIGHT).build());

        String previousSearch = searchBox != null ? searchBox.getValue() : "";
        int sy = height - SEARCH_BOX_HEIGHT - SEARCH_BOX_MARGIN;
        searchBox = new EditBox(minecraft.font, SEARCH_BOX_MARGIN, sy, SEARCH_BOX_WIDTH, SEARCH_BOX_HEIGHT, Component.empty());
        searchBox.setHint(Component.translatable("menu.essenceofminecraft.enchanting.search").withStyle(EditBox.DEFAULT_HINT_STYLE));
        searchBox.setMaxLength(64);
        searchBox.setValue(previousSearch);
        addRenderableWidget(searchBox);
    }

    private void computeFillFraction() {
        int discovered = enchantmentsWithCompatibleItems.size();
        long total = ModUtils.MC.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .listElements()
                .filter(e -> !e.is(ModTags.Enchantments.UNOBTAINABLE))
                .count();
        fillFraction = total > 0 ? (float) discovered / total : 0f;
        fillFraction = Math.max(0f, Math.min(1f, fillFraction));
    }

    private void onBack() {
        minecraft.gui.setScreen(previousScreen);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            onBack();
            return true;
        }
        return super.keyPressed(event);
    }

    private void generateSpriteGrid() {
        gridWidth = (width + SPRITE_SIDE - 1) / SPRITE_SIDE;
        gridHeight = (height + SPRITE_SIDE - 1) / SPRITE_SIDE;
        spriteGrid = new Identifier[gridHeight][gridWidth];
        int spriteCount = gridHeight * gridWidth;
        int bookCount = intRound(Mth.lerp(fillFraction, 0D, spriteCount * 6));
        int currentBooks = 0;
        List<Identifier> sprites = new ArrayList<>(spriteCount);
        while (sprites.size() < spriteCount) {
            int remainingBooks = bookCount - currentBooks;
            if (remainingBooks <= 0) {
                sprites.add(ZERO_BOOK_SPRITES.getFirst());
                continue;
            }
            int remainingSprites = spriteCount - sprites.size();
            if (remainingSprites * 6 <= remainingBooks) {
                sprites.add(SIX_BOOK_SPRITES.get(random.nextInt(2)));
                currentBooks += 6;
                continue;
            }
            if (random.nextBoolean()) {
                currentBooks += 4;
                sprites.add(FOUR_BOOK_SPRITES.get(random.nextInt(4)));
            } else {
                currentBooks += 3;
                sprites.add(THREE_BOOK_SPRITES.get(random.nextInt(3)));
            }
        }
        Collections.shuffle(sprites, random);
        int sprite = 0;
        for (int r = 0; r < gridHeight; r++) {
            for (int c = 0; c < gridWidth; c++) {
                spriteGrid[r][c] = sprites.get(sprite++);
            }
        }
    }

    private void generateEnchantmentDiagram() {
        nodes.clear();
        purpleEdgesByIndex = new ArrayList<>();
        purpleNodesByIndex = new ArrayList<>();
        redEdgesByIndex = new ArrayList<>();
        redNodesByIndex = new ArrayList<>();

        List<Enchantment> enchantments = new ArrayList<>(enchantmentsWithCompatibleItems.keySet());
        if (enchantments.isEmpty()) {
            gridRows = gridCols = 0;
            adjacency = new ArrayList<>();
            return;
        }

        enchantments = sortEnchantments(enchantments);
        int n = enchantments.size();

        int[] rawTextWidths = new int[n];
        for (int i = 0; i < n; i++) {
            rawTextWidths[i] = minecraft.font.width(enchantments.get(i).description().getString());
        }
        int rawNodeHeight = minecraft.font.lineHeight + TEXT_PAD_V * 2;

        int[] dims = computeGridDims(n);
        gridRows = dims[0];
        gridCols = dims[1];

        float cellW = areaW() / (float) gridCols;
        float cellH = areaH() / (float) gridRows;

        nodeScale = computeSharedNodeScale(rawTextWidths, rawNodeHeight, cellW, cellH);
        int nodeHeight = (int) (rawNodeHeight * nodeScale);

        computeCompatibilityMatrices(enchantments);

        int[] rowOf = new int[n];
        int[] colOf = new int[n];
        placeNodesInPowerOrder(rowOf, colOf, n);
        int[][] gridCells = buildGridCells(rowOf, colOf, n);

        int[] spawnPositionOf = randomSpawnOrder(n);

        placeNodesFromGrid(gridCells, enchantments, rawTextWidths, nodeHeight, cellW, cellH, n, spawnPositionOf);

        adjacency = buildAdjacencyFromGrid(gridCells, n);
        precomputePaths(n);

        if (selectedIndex != null && selectedIndex >= n) {
            selectedIndex = null;
        }
    }

    private int[] randomSpawnOrder(int n) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        IntArrays.shuffle(order, random);
        int[] spawnPositionOf = new int[n];
        for (int slot = 0; slot < n; slot++) {
            spawnPositionOf[order[slot]] = slot;
        }
        return spawnPositionOf;
    }

    private float computeSharedNodeScale(int[] rawTextWidths, int rawNodeHeight, float cellW, float cellH) {
        float scale = MAX_SCALE;
        for (int w : rawTextWidths) {
            float rawWidth = w + TEXT_PAD_H * 2;
            scale = Math.min(scale, (cellW - NODE_GAP * 2) / rawWidth);
        }
        scale = Math.min(scale, (cellH - NODE_GAP * 2) / rawNodeHeight);
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    private void computeCompatibilityMatrices(List<Enchantment> enchantments) {
        int n = enchantments.size();
        boolean[][] shares = new boolean[n][n];
        boolean[][] compat = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                Set<Item> s1 = enchantmentsWithCompatibleItems.get(enchantments.get(i));
                Set<Item> s2 = enchantmentsWithCompatibleItems.get(enchantments.get(j));
                boolean shared = false;
                if (s1 != null && s2 != null) {
                    Set<Item> intersection = new HashSet<>(s1);
                    intersection.retainAll(s2);
                    shared = !intersection.isEmpty();
                }
                boolean compatible = EnchantmentUtils.areCompatible(
                        enchantments.get(i), enchantments.get(j), Minecraft.getInstance().level);
                shares[i][j] = shares[j][i] = shared;
                compat[i][j] = compat[j][i] = compatible;
            }
        }
        this.sharesMatrix = shares;
        this.compatibleMatrix = compat;
    }

    private void placeNodesInPowerOrder(int[] rowOf, int[] colOf, int n) {
        for (int i = 0; i < n; i++) {
            rowOf[i] = i / gridCols;
            colOf[i] = i % gridCols;
        }
    }

    private int[][] buildGridCells(int[] rowOf, int[] colOf, int n) {
        int[][] gridCells = new int[gridRows][gridCols];
        for (int[] row : gridCells) Arrays.fill(row, EMPTY_CELL);
        for (int i = 0; i < n; i++) {
            gridCells[rowOf[i]][colOf[i]] = i;
        }
        return gridCells;
    }

    private List<IntList> buildAdjacencyFromGrid(int[][] gridCells, int n) {
        List<IntList> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new IntArrayList());

        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridCols; c++) {
                int cur = gridCells[r][c];
                if (cur == EMPTY_CELL) continue;
                if (c + 1 < gridCols && gridCells[r][c + 1] != EMPTY_CELL) {
                    linkAdjacency(adj, cur, gridCells[r][c + 1]);
                }
                if (r + 1 < gridRows && gridCells[r + 1][c] != EMPTY_CELL) {
                    linkAdjacency(adj, cur, gridCells[r + 1][c]);
                }
            }
        }
        return adj;
    }

    private void linkAdjacency(List<IntList> adj, int a, int b) {
        adj.get(a).add(b);
        adj.get(b).add(a);
    }

    private void placeNodesFromGrid(int[][] gridCells, List<Enchantment> enchantments,
                                    int[] rawTextWidths, int nodeHeight,
                                    float cellW, float cellH, int n, int[] spawnPositionOf) {
        for (int i = 0; i < n; i++) nodes.add(null);

        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridCols; c++) {
                int idx = gridCells[r][c];
                if (idx == EMPTY_CELL) continue;

                int nodeWidth = (int) ((rawTextWidths[idx] + TEXT_PAD_H * 2) * nodeScale);
                float x = clampToArea(NODE_PADDING + c * cellW + cellW / 2f, NODE_PADDING, areaW(), nodeWidth);
                float y = clampToArea(NODE_PADDING + r * cellH + cellH / 2f, NODE_PADDING, areaH(), nodeHeight);

                float spawnT = (spawnPositionOf[idx] / (float) n) * SETUP_SECONDS;
                nodes.set(idx, new EnchantmentNode(
                        enchantments.get(idx), x, y, nodeWidth, nodeHeight, spawnT, r, c, idx));
            }
        }
    }

    private float clampToArea(float center, int areaStart, int areaSize, int nodeSize) {
        if (areaSize < nodeSize) return areaStart + areaSize / 2f;
        float half = nodeSize / 2f;
        return Math.max(areaStart + half, Math.min(center, areaStart + areaSize - half));
    }

    private void precomputePaths(int n) {
        for (int i = 0; i < n; i++) {
            int[] purpleParent = bfs(i, adjacency, null);
            LongSet purpleEdges = new LongOpenHashSet();
            IntSet purpleEndpoints = new IntOpenHashSet();
            for (int j = 0; j < n; j++) {
                if (j == i) continue;
                if (sharesMatrix[i][j] && compatibleMatrix[i][j] && purpleParent[j] != -2) {
                    traceBackEdges(j, purpleParent, purpleEdges);
                    purpleEndpoints.add(j);
                }
            }

            int[] redParent = dijkstraAvoidingEdges(i, adjacency, purpleEdges);
            LongSet redEdges = new LongOpenHashSet();
            IntSet redEndpoints = new IntOpenHashSet();
            for (int j = 0; j < n; j++) {
                if (j == i) continue;
                if (sharesMatrix[i][j] && !compatibleMatrix[i][j] && redParent[j] != -2) {
                    traceBackEdges(j, redParent, redEdges);
                    redEndpoints.add(j);
                }
            }

            purpleEdgesByIndex.add(purpleEdges);
            purpleNodesByIndex.add(purpleEndpoints);
            redEdgesByIndex.add(redEdges);
            redNodesByIndex.add(redEndpoints);
        }
    }

    private int[] bfs(int source, List<IntList> adj, LongSet excludedEdges) {
        int n = adj.size();
        int[] parent = new int[n];
        Arrays.fill(parent, -2);
        parent[source] = -1;
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        queue.enqueue(source);
        while (!queue.isEmpty()) {
            int cur = queue.dequeueInt();
            IntList neighbors = adj.get(cur);
            for (int i = 0; i < neighbors.size(); i++) {
                int next = neighbors.getInt(i);
                if (parent[next] != -2) continue;
                if (excludedEdges != null && excludedEdges.contains(edgeKey(cur, next))) continue;
                parent[next] = cur;
                queue.enqueue(next);
            }
        }
        return parent;
    }

    private int[] dijkstraAvoidingEdges(int source, List<IntList> adj, LongSet highCostEdges) {
        int n = adj.size();
        int[] parent = new int[n];
        int[] dist = new int[n];
        Arrays.fill(parent, -2);
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;
        parent[source] = -1;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{source, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0];
            int d = cur[1];
            if (d > dist[u]) continue;

            IntList neighbors = adj.get(u);
            for (int i = 0; i < neighbors.size(); i++) {
                int v = neighbors.getInt(i);
                long key = edgeKey(u, v);
                int weight = highCostEdges.contains(key) ? RED_AVOID_WEIGHT : 1;
                int nd = d + weight;
                if (nd < dist[v]) {
                    dist[v] = nd;
                    parent[v] = u;
                    pq.add(new int[]{v, nd});
                }
            }
        }
        return parent;
    }

    private void traceBackEdges(int target, int[] parent, LongSet edgesOut) {
        int cur = target;
        while (parent[cur] != -1) {
            int p = parent[cur];
            edgesOut.add(edgeKey(cur, p));
            cur = p;
        }
    }

    private List<Enchantment> sortEnchantments(List<Enchantment> input) {
        List<Enchantment> sorted = new ArrayList<>(input);
        sorted.sort(Comparator.comparing(e -> e.description().getString()));
        return sorted;
    }

    private float elapsedSeconds() {
        return (System.currentTimeMillis() - startTime) / 1000.0f;
    }

    private EnchantmentNode findNodeAt(double mouseX, double mouseY) {
        float now = elapsedSeconds();
        for (EnchantmentNode node : nodes) {
            if (node.hasNotSpawned(now)) continue;
            int x = (int) (node.x - node.width / 2f);
            int y = (int) (node.y - node.height / 2f);
            if (mouseX >= x && mouseX < x + node.width && mouseY >= y && mouseY < y + node.height) {
                return node;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Integer oldIndex = selectedIndex;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            EnchantmentNode clicked = findNodeAt(event.x(), event.y());
            if (clicked != null) {
                selectedIndex = clicked.index;
            } else {
                selectedIndex = null;
            }
        }
        if (!Objects.equals(oldIndex, selectedIndex)) {
            click();
        }
        return super.mouseClicked(event, doubleClick);
    }

    private @NonNull String getQuery() {
        return searchBox != null ? searchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";
    }

    private boolean isDimmed(EnchantmentNode node) {
        String query = getQuery();
        if (selectedIndex == null && query.isBlank()) return false;

        boolean sharesWithSelected = selectedIndex != null
                && (node.index == selectedIndex || sharesMatrix[selectedIndex][node.index]);
        boolean matchesQuery = !query.isBlank()
                && node.enchantment.description().getString().toLowerCase(Locale.ROOT).contains(query);

        return !sharesWithSelected && !matchesQuery;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        renderGridLines(graphics);
        renderNodes(graphics);
        EnchantmentNode node = findNodeAt(mouseX, mouseY);
        if (node != null) {
            CustomEnchantingScreen.renderEnchantmentTooltip(graphics, mouseX, mouseY, node.enchantment, menu, false);
        }
    }

    private void renderGridLines(GuiGraphicsExtractor graphics) {
        float now = elapsedSeconds();
        LongSet purpleEdges = selectedIndex != null ? purpleEdgesByIndex.get(selectedIndex) : LongSets.emptySet();
        LongSet redEdges = selectedIndex != null ? redEdgesByIndex.get(selectedIndex) : LongSets.emptySet();

        for (int i = 0; i < nodes.size(); i++) {
            IntList neighbors = adjacency.get(i);
            for (int k = 0; k < neighbors.size(); k++) {
                int j = neighbors.getInt(k);
                if (j <= i) continue;
                EnchantmentNode n1 = nodes.get(i);
                EnchantmentNode n2 = nodes.get(j);
                if (n1.hasNotSpawned(now) || n2.hasNotSpawned(now)) continue;

                int color;
                if (selectedIndex == null) {
                    boolean endpointDimmed = isDimmed(n1) || isDimmed(n2);
                    color = endpointDimmed ? dim(GRID_LINE_COLOR) : GRID_LINE_COLOR;
                } else {
                    long key = edgeKey(i, j);
                    if (purpleEdges.contains(key)) {
                        color = CONNECTION_HIGHLIGHT_COLOR;
                    } else if (redEdges.contains(key)) {
                        color = CONNECTION_INCOMPATIBLE_COLOR;
                    } else {
                        color = dim(GRID_LINE_COLOR);
                    }
                }
                drawLine(graphics, n1.x, n1.y, n2.x, n2.y, color);
            }
        }
    }


    private int dim(int color) {
        return (color & 0x00FFFFFF) | (LOW_OPACITY << 24);
    }

    private void drawLine(GuiGraphicsExtractor graphics, float x1, float y1, float x2, float y2, int color) {
        int half = GRID_LINE_THICKNESS / 2;
        if (Math.abs(y1 - y2) < 0.5f) {
            int xa = (int) Math.min(x1, x2) - LINE_CORNER_EXTENSION;
            int xb = (int) Math.max(x1, x2) + LINE_CORNER_EXTENSION;
            int y = (int) y1;
            graphics.fill(xa, y - half, xb, y + half + 1, color);
        } else {
            int ya = (int) Math.min(y1, y2) - LINE_CORNER_EXTENSION;
            int yb = (int) Math.max(y1, y2) + LINE_CORNER_EXTENSION;
            int x = (int) x1;
            graphics.fill(x - half, ya, x + half + 1, yb, color);
        }
    }

    private void renderNodes(GuiGraphicsExtractor graphics) {
        float now = elapsedSeconds();
        for (EnchantmentNode node : nodes) {
            if (node.hasNotSpawned(now)) continue;

            boolean dim = isDimmed(node);
            boolean isRed = selectedIndex != null && node.index != selectedIndex
                    && redNodesByIndex.get(selectedIndex).contains(node.index);

            renderNode(graphics, node, dim, isRed, now);
        }
    }

    private void renderNode(GuiGraphicsExtractor graphics, EnchantmentNode node,
                            boolean dim, boolean isRed, float now) {
        float progress = node.getSpawnProgress(now);
        if (progress <= 0f) return;
        if (!node.hasClicked) {
            click();
            node.hasClicked = true;
        }

        float spawnScale = easeOutBack(progress);
        int sw = (int) (node.width * spawnScale);
        int sh = (int) (node.height * spawnScale);
        int x = (int) (node.x - sw / 2f);
        int y = (int) (node.y - sh / 2f);

        boolean isSelected = selectedIndex != null && node.index == selectedIndex;

        int baseColor = isRed ? NODE_INCOMPATIBLE_COLOR
                : isSelected ? NODE_SELECTED_COLOR
                : NODE_DEFAULT_COLOR;
        int alpha = (int) ((baseColor >>> 24) * progress);
        if (dim) alpha = (int) (alpha * (LOW_OPACITY / 255.0f));
        int nodeColor = (baseColor & 0x00FFFFFF) | (alpha << 24);

        graphics.blit(GuiPipeline.TEXTURED, NODE_TEXTURE,
                x, y, 0, 0, sw, sh, sw, sh, nodeColor);

        String text = node.enchantment.description().getString();
        int tw = minecraft.font.width(text);
        int textColor = isRed ? 0xFFFF5555 : 0xFFFFFFFF;
        if (dim) textColor = (textColor & 0x00FFFFFF) | (LOW_OPACITY << 24);

        float textScale = nodeScale * spawnScale;
        int scaledTw = (int) (tw * textScale);
        int scaledTh = (int) (minecraft.font.lineHeight * textScale);
        int tx = x + (sw - scaledTw) / 2;
        int ty = y + (sh - scaledTh) / 2;

        graphics.pose().pushMatrix();
        graphics.pose().translate(tx, ty);
        graphics.pose().scale(textScale);
        graphics.text(minecraft.font, text, 0, 0, textColor);
        graphics.pose().popMatrix();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (spriteGrid == null) return;
        for (int r = 0; r < gridHeight; r++) {
            for (int c = 0; c < gridWidth; c++) {
                int x = c * SPRITE_SIDE, y = r * SPRITE_SIDE;
                if (x < width && y < height) {
                    graphics.blit(GuiPipeline.TEXTURED, spriteGrid[r][c],
                            x, y, 0, 0, SPRITE_SIDE, SPRITE_SIDE, SPRITE_SIDE, SPRITE_SIDE);
                }
            }
        }
    }

    @Override
    public void repositionElements() {
        super.repositionElements();
        generateSpriteGrid();
        generateEnchantmentDiagram();
    }


    @Override
    public void onClose() {
        super.onClose();
        Player player = minecraft.player;
        if (player.isRemoved() && player.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION) {
            this.previousScreen.onClose();
        }
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    private static class EnchantmentNode {
        final Enchantment enchantment;
        final int width, height;
        final float spawnTime;
        public boolean hasClicked = false;
        int row, col, index;
        float x, y;

        EnchantmentNode(Enchantment e, float x, float y, int w, int h, float spawnTime,
                        int row, int col, int index) {
            this.enchantment = e;
            this.x = x;
            this.y = y;
            this.width = w;
            this.height = h;
            this.spawnTime = spawnTime;
            this.row = row;
            this.col = col;
            this.index = index;
        }

        boolean hasNotSpawned(float t) {
            return t < spawnTime;
        }

        float getSpawnProgress(float t) {
            if (t < spawnTime) return 0f;
            return Math.min(1f, (t - spawnTime) / SPAWN_DURATION);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof EnchantmentNode n && Objects.equals(enchantment, n.enchantment);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(enchantment);
        }
    }
}
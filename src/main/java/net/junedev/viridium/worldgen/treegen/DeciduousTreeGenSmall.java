package net.junedev.viridium.worldgen.treegen;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

import net.junedev.viridium.blocks.sets.TreeBlockSet;
import net.minecraft.world.World;

public class DeciduousTreeGenSmall extends TreeWorldgenBase {

    public final int baseTrunkHeight; // Original default: 8
    public final int trunkHeightVariance; // Original default: 4
    public final double trunkHeightPercent; // Original default: 0.30D
    public final int leafCanopyWidth; // Original default: 8
    public final int leafCanopyWidthVariance; // Original default: 6

    public DeciduousTreeGenSmall(boolean par1, TreeBlockSet blockSet, int baseTrunkHeight, int trunkHeightVariance,
        double trunkHeightPercent, int leafCanopyWidth, int leafCanopyWidthVariance) {
        this(
            par1,
            blockSet,
            SaplingLayout.SINGLE,
            baseTrunkHeight,
            trunkHeightVariance,
            trunkHeightPercent,
            leafCanopyWidth,
            leafCanopyWidthVariance);
    }

    public DeciduousTreeGenSmall(boolean par1, TreeBlockSet blockSet, SaplingLayout saplingLayout, int baseTrunkHeight,
        int trunkHeightVariance, double trunkHeightPercent, int leafCanopyWidth, int leafCanopyWidthVariance) {
        super(par1, blockSet, saplingLayout);

        this.baseTrunkHeight = baseTrunkHeight; // The base height for trees
        this.trunkHeightVariance = trunkHeightVariance; // The max extra height that a tree (via main trunk) can have
        this.trunkHeightPercent = trunkHeightPercent; // What percent of the total height the main trunk extends
        this.leafCanopyWidth = leafCanopyWidth; // How many blocks will this tree cover
        this.leafCanopyWidthVariance = leafCanopyWidthVariance; // How many extra blocks can the canopy extend
    }

    // Store the last seed that was used to generate a tree
    private static long lastSeed = 1234;

    @Override
    boolean checkTreeShape(World world, Random rand, int x, int y, int z, int height, double radius) {
        final int trunkPercent = (int) (height * this.trunkHeightPercent);
        // Draw the main trunk
        return check1x1Trunk(x, y, z, trunkPercent, blockSet.log, world);
        // Generate the branches
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        // Store the seed
        lastSeed = rand.nextLong();

        final int height = rand.nextInt(this.trunkHeightVariance) + this.baseTrunkHeight;
        final double radius = (this.leafCanopyWidth + rand.nextInt(this.leafCanopyWidthVariance)) / 2.0D;
        final int trunkPercent = (int) (height * this.trunkHeightPercent);

        // Make sure the tree can generate
        if (!checkTree(world, new Random(lastSeed), x, y, z, height, radius)) return false;

        return generateTree(world, new Random(lastSeed), x, y, z, height, radius, trunkPercent);
    }

    protected boolean generateTree(World world, Random rand, int x, int y, int z, int height, double radius,
        int trunkPercent) {
        // Draw the main trunk
        if (place1x1Trunk(x, y, z, height, blockSet.log, world)) {
            generateCanopyBlob(world, rand, x, y + trunkPercent, z, height, radius);
            return true;
        }

        return false;
    }

    public void generateCanopyBlob(World world, Random rand, int x, int y, int z, int height, double radius) {
        int branchWidth = (int) radius;

        double[] average = { 0, 0, 0 };
        int[] start = { x, y, z };

        // Generate the branches
        placeRadialSymmetricBranches(start, branchWidth, blockSet.log, world);
        placeLeavesCircle(x, y, z, radius+0.5, blockSet.leaves, world);
        placeLeavesCircle(x, y + 1, z, radius+0.4, blockSet.leaves, world);
        placeLeavesCircle(x, y + 2, z, 1, blockSet.leaves, world);
        setLeafBlock(world, x, y + 3, z, blockSet.leaves);

        // generateAllFoliage(world, rand, x, y, z, height, radius, branches);
    }
}

package net.junedev.viridium.worldgen.treegen;

import java.util.Random;

import net.junedev.viridium.blocks.sets.WoodBlockSet;
import net.junedev.viridium.blocks.sets.large_tree.LargeTreeBlockSet;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class GiantSequoiaTreeGen extends LargeTreeWorldGenBase {

    public Block leafBlock;
    public Block trunkBlock;
    public int baseTrunkHeight; // Original default: 55

    public int trunkHeightVariance; // Original default: 10
    public double trunkHeightPercent; // Original default: 0.70D
    public double trunkPercentClose; // Original default: 0.30D
    public double trunkPercentMiddle; // Original default: 0.20D
    public double trunkPercentFar; // Original default: 0.10D

    public int baseBranchCount; // Original default: 2
    public int maxExtraBranches; // Original default: 4
    public int leafCanopyWidth; // Original default: 8
    public int leafCanopyWidthVariance; // Original default: 6

    public GiantSequoiaTreeGen(boolean par1, WoodBlockSet blockSet, int baseTrunkHeight, int trunkHeightVariance,
        double trunkHeightPercent, double trunkPercentClose, double trunkPercentMiddle, double trunkPercentFar,
        int baseBranchCount, int maxExtraBranches, int leafCanopyWidth, int leafCanopyWidthVariance) {
        super(par1);

        if (!(blockSet instanceof LargeTreeBlockSet largeTreeBlockSet))
            throw new IllegalArgumentException("Tree generation requires a tree block set");

        this.leafBlock = largeTreeBlockSet.leaves;
        this.trunkBlock = largeTreeBlockSet.log;

        this.baseTrunkHeight = baseTrunkHeight; // The base height for trees
        this.trunkHeightVariance = trunkHeightVariance; // The max extra height that a tree (via main trunk) can have
        this.trunkHeightPercent = trunkHeightPercent; // What percent of trunk height do leaf blobs start
        this.trunkPercentClose = trunkPercentClose; // Percent of height that 4x4 plus sign extends
        this.trunkPercentMiddle = trunkPercentMiddle; // Percent of height that 4x4 corners extend
        this.trunkPercentFar = trunkPercentFar; // Percent of height that 6x6 plus sign

        this.baseBranchCount = baseBranchCount; // The total number of branches + leaf blobs on the tree
        this.maxExtraBranches = maxExtraBranches; // The max additional branches that can occur on the tree
        this.leafCanopyWidth = leafCanopyWidth; // How many blocks will this tree cover
        this.leafCanopyWidthVariance = leafCanopyWidthVariance; // How many extra blocks can the canopy extend
    }

    // Store the last seed that was used to generate a tree
    private static long lastSeed = 1234;

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        // Store the seed
        lastSeed = rand.nextLong();

        // Make sure the tree can generate
        if (!checkTree(world, new Random(lastSeed), x, y, z)) return false;

        return generateTree(world, new Random(lastSeed), x, y, z);
    }

    protected boolean checkTree(World world, Random rand, int x, int y, int z) {
        final int height = rand.nextInt(this.trunkHeightVariance) + this.baseTrunkHeight;
        final double radius = (this.leafCanopyWidth + rand.nextInt(this.leafCanopyWidthVariance)) / 2.0D;
        final int chunkCheck = (int) Math.ceil(radius) + 5;
        final int trunkPercent = (int) (height * this.trunkHeightPercent);

        // Make sure that a tree can grow on the soil
        if (!hasValidSoil(world, x, y, z, SaplingLayout.TWO_BY_TWO)) return false;

        // make sure that we have room to grow the tree
        if (y >= 256 - height - 4) return false;

        // Make sure that the tree can fit in the world
        if (y < 1 || y + height + 4 > 256) return false;

        // Make sure that all the needed chunks are loaded
        if (!world.checkChunksExist(
            x - chunkCheck,
            y - chunkCheck,
            z - chunkCheck,
            x + chunkCheck,
            y + chunkCheck,
            z + chunkCheck)) return false;

        // Draw the main trunk
        if (!check2x2Trunk(x, y, z, trunkPercent + 3, this.trunkBlock, world, false)) return false;
        // Generate the branches
        // if (!checkBranches(world, rand, x, y + trunkPercent, z, height - trunkPercent - 1, radius)) return false;

        return true;
    }

    protected boolean generateTree(World world, Random rand, int x, int y, int z) {
        final int height = rand.nextInt(this.trunkHeightVariance) + this.baseTrunkHeight;
        final double radius = (this.leafCanopyWidth + rand.nextInt(this.leafCanopyWidthVariance)) / 2.0D;
        final int chunkCheck = (int) Math.ceil(radius) + 1;
        final int trunkPercent = (int) (height * this.trunkHeightPercent);
        final int plusSignPercent = (int) (height * this.trunkPercentClose);

        // Make sure that a tree can grow on the soil
        if (!hasValidSoil(world, x, y, z, SaplingLayout.TWO_BY_TWO)) return false;

        // make sure that we have room to grow the tree
        if (y >= 256 - height - 4) return false;

        // Make sure that the tree can fit in the world
        if (y < 1 || y + height + 4 > 256) return false;

        // Make sure that all the needed chunks are loaded
        if (!world.checkChunksExist(
            x - chunkCheck,
            y - chunkCheck,
            z - chunkCheck,
            x + chunkCheck,
            y + chunkCheck,
            z + chunkCheck)) return false;

        // Draw the main trunk
        if (place4x4PlusSignTrunk(x, y, z, plusSignPercent, this.trunkBlock, world)) {
            place4x4PlusSignTrunk(x, y, z, plusSignPercent, this.trunkBlock, world);
        }
        if (place2x2Trunk(x, y, z, trunkPercent + 3, this.trunkBlock, world)) {
            // Generate the branches
            // generateBranches2x2(world, rand, x, y + trunkPercent, z, height - trunkPercent - 1, radius, -4);
            place2x2Trunk(x, y + trunkPercent + 3, z, height - trunkPercent - 3, this.trunkBlock, world);

            return true;
        }

        return false;
    }
}

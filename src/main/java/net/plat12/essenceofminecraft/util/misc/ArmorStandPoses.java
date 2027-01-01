package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.core.Rotations;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArmorStandPoses {

    private static final List<String> POSE_COMMANDS = List.of(
            "Pose:{Head:[330f,0f,0f],LeftLeg:[11f,0f,0f],RightLeg:[348f,0f,0f],LeftArm:[0f,0f,234f],RightArm:[0f,0f,124f]}}",
            "Pose:{LeftArm:[0f,0f,270f],RightArm:[0f,0f,90f]}}",
            "Pose:{LeftArm:[0f,0f,214f],RightArm:[0f,0f,18f]}}",
            "Pose:{LeftArm:[303f,37f,360f],RightArm:[303f,326f,360f]}}",
            "Pose:{Head:[0f,0f,16f],LeftLeg:[332f,0f,0f],RightLeg:[23f,0f,0f],LeftArm:[271f,0f,27f],RightArm:[253f,360f,18f]}}",
            "Pose:{Body:[0f,6f,0f],LeftLeg:[23f,0f,0f],RightLeg:[332f,0f,0f],LeftArm:[230f,281f,0f],RightArm:[145f,338f,327f]}}",
            "Pose:{Head:[39f,0f,0f],LeftLeg:[0f,0f,348f],RightLeg:[0f,0f,14f],LeftArm:[328f,330f,0f],RightArm:[171f,0f,325f]}}",
            "Pose:{Body:[0f,6f,0f],Head:[0f,348f,0f],LeftLeg:[348f,0f,0f],RightLeg:[17f,0f,0f],LeftArm:[271f,334f,0f],RightArm:[0f,0f,6f]}}",
            "Pose:{Head:[334f,0f,0f],LeftArm:[181f,0f,12f],RightArm:[181f,0f,346f]}}",
            "Pose:{Body:[4f,0f,0f],Head:[21f,0f,0f],LeftLeg:[27f,0f,0f],RightLeg:[23f,0f,0f],LeftArm:[354f,0f,0f],RightArm:[354f,0f,0f]}}",
            "Pose:{Body:[356f,4f,0f],Head:[334f,0f,4f],LeftLeg:[348f,311f,0f],RightLeg:[338f,37f,0f],LeftArm:[316f,328f,336f],RightArm:[320f,53f,23f]}}"

    );
    private static final Pattern POSE_FIELD_PATTERN = Pattern.compile(
            "(Head|Body|LeftArm|RightArm|LeftLeg|RightLeg):\\[([-\\d.]+)f,([-\\d.]+)f,([-\\d.]+)f]"
    );

    private static final List<ArmorStandPose> POSES = buildPoses();
    private static final int POSE_COUNT = POSES.size();


    private static List<ArmorStandPose> buildPoses() {
        List<ArmorStandPose> result = new ArrayList<>();
        result.add(ArmorStandPose.DEFAULT);
        POSE_COMMANDS.forEach(c -> {
            ArmorStandPose pose = parse(c);
            if (pose != null) {
                result.add(pose);
            }
        });
        return result;
    }

    public static void cyclePose(ArmorStand stand) {
        int currentPose = POSES.indexOf(stand.getArmorStandPose());
        int nextPose = currentPose < 0 ? 0 : (currentPose + 1) % POSE_COUNT;
        stand.setArmorStandPose(POSES.get(nextPose));
    }

    public static int getPoseIndex(ArmorStand stand) {
        return Math.max(POSES.indexOf(stand.getArmorStandPose()), 0);
    }

    public static boolean setPose(ArmorStand stand, int index) {
        ArmorStandPose newPose = POSES.get(index);
        if (newPose != stand.getArmorStandPose()) {
            stand.setArmorStandPose(newPose);
            return true;
        }
        return false;

    }


    public static ArmorStandPose parse(String command) {
        int poseStart = command.indexOf("Pose:{");
        if (poseStart == -1) {
            return null;
        }

        String poseSection = command.substring(poseStart + 6);

        Matcher matcher = POSE_FIELD_PATTERN.matcher(poseSection);

        Rotations head = ArmorStand.DEFAULT_HEAD_POSE;
        Rotations body = ArmorStand.DEFAULT_BODY_POSE;
        Rotations leftArm = ArmorStand.DEFAULT_LEFT_ARM_POSE;
        Rotations rightArm = ArmorStand.DEFAULT_RIGHT_ARM_POSE;
        Rotations leftLeg = ArmorStand.DEFAULT_LEFT_LEG_POSE;
        Rotations rightLeg = ArmorStand.DEFAULT_RIGHT_LEG_POSE;


        while (matcher.find()) {
            String field = matcher.group(1);
            float x = Float.parseFloat(matcher.group(2));
            float y = Float.parseFloat(matcher.group(3));
            float z = Float.parseFloat(matcher.group(4));

            Rotations rotation = new Rotations(x, y, z);

            switch (field) {
                case "Head" -> head = rotation;
                case "Body" -> body = rotation;
                case "LeftArm" -> leftArm = rotation;
                case "RightArm" -> rightArm = rotation;
                case "LeftLeg" -> leftLeg = rotation;
                case "RightLeg" -> rightLeg = rotation;
            }
        }

        return new ArmorStandPose(head, body, leftArm, rightArm, leftLeg, rightLeg);
    }

}

package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.TeleopController;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "BLUE TeleOp", group = "0 - Game Ready")
public class BlueTeleOp extends OpMode {

    Follower follower;
    private Robot robot;
    private TeleopController controls;

    @Override
    public void init() {
        robot = new Robot(hardwareMap, false);
        follower = Constants.create(hardwareMap);
        follower.setPose(com.pedropathing.math.Pose.zero());
        controls = new TeleopController(robot, follower, gamepad1, gamepad2);

        telemetry.addLine("Initialized! RED");
        telemetry.update();
    }

    @Override
    public void loop() {
        controls.update(gamepad1, gamepad2);

        Scheduler.execute();
        robot.update();
    }
}
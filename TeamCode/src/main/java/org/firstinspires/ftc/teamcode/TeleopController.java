package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import org.firstinspires.ftc.teamcode.helpers.Button;

public class TeleopController {

    private final Robot robot;
    final Follower follower;

    //Driver A buttons
    private final Button driverA;
    private final Button driverB;
    private final Button driverX;
    private final Button driverY;
    private final Button driverLBump;
    private final Button driverRBump;
    private final Button driverResetHeading;

    //Driver B Buttons
    private final Button shooterB;
    private final Button shooterY;
    final Button shooterRBump;
    final Button shooterLBump;

    private double headingOffset = 0.0;
    final Button shooterUpDPad;
    final Button shooterDownDPad;
    private final Button shooterX;
    final Button shooterBack;

    public TeleopController(Robot robot, Follower follower, Gamepad gamepad1, Gamepad gamepad2) {
        this.robot = robot;
        this.follower = follower;

        //driver Button binding
        this.driverA = new Button(() -> gamepad1.a);
        this.driverB = new Button(() -> gamepad1.b);
        this.driverX = new Button(() -> gamepad1.x);
        this.driverY = new Button(() -> gamepad1.y);
        this.driverLBump = new Button(() -> gamepad1.left_bumper);
        this.driverRBump = new Button(() -> gamepad1.right_bumper);
        this.driverResetHeading = new Button(() -> gamepad1.back);

        //Shooter Button Binding
        this.shooterB = new Button(() -> gamepad2.b);
        this.shooterY = new Button(() -> gamepad2.y);
        this.shooterRBump = new Button(() -> gamepad2.right_bumper);
        this.shooterLBump = new Button(() -> gamepad2.left_bumper);
        this.shooterUpDPad = new Button(() -> gamepad2.dpad_up);
        this.shooterDownDPad = new Button(() -> gamepad2.dpad_down);
        this.shooterX = new Button(() -> gamepad2.x);
        this.shooterBack = new Button(() -> gamepad2.back);
    }

    public void update(Gamepad gamepad1, Gamepad gamepad2) {
        // Handle driver controls
        if (driverA.wasJustPressed()) {            schedule(robot.IntakeManager.toggleIntakeMode);}
        if (driverB.wasJustPressed()) {            schedule(robot.IntakeManager.toggleReverseIntakeMode);}
        if (driverX.wasJustPressed()) {            schedule(robot.IntakeManager.toggleReverseIntake);}
        if (driverY.wasJustPressed()) {            schedule(robot.IntakeManager.toggleHarvester);}

        // Reset heading for field-centric mode
        if (driverResetHeading.wasJustPressed()) {
            follower.setPose(Pose.zero());
            headingOffset = follower.pose().heading();
        }

        double teleopScale = (driverLBump.isHeld() || driverRBump.isHeld()) ? 0.75 : 2.0;
        double forward = teleopScale * -gamepad1.left_stick_y;
        double lateral = teleopScale * gamepad1.left_stick_x;
        double turn    = teleopScale * -gamepad1.right_stick_x;

        double currentHeading = -(follower.pose().heading() - headingOffset);
        DrivePowers powers = ManualDrive.fieldCentric(forward, lateral, turn, currentHeading);

        follower.manual(powers);
        follower.update();


        // Handle operator/shooter controls
        robot.aimSystem.manualInfluence = gamepad2.left_stick_x;
        if (shooterB.wasJustPressed())    schedule(robot.ToggleSpinUp);
        if (shooterX.wasJustPressed())    schedule(robot.ToggleGate);
        if (shooterY.wasJustPressed())    schedule(robot.ToggleFlower);
    }
}
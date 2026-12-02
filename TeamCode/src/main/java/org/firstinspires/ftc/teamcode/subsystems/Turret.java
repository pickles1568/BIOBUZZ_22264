package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.bylazar.battery.PanelsBattery;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.panels.Panels;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.helpers.Button;

@Configurable
public class Turret {

    public double defaultRPM = 3400;   // USED ALWAYS IN CURRENT CODE

    final double encoderResolutionTPR = 28.0;
    final double MaxRPM = 6000;

    public DcMotorEx Flywheel;
    private PanelsTelemetry panelsTelemetry = PanelsTelemetry.INSTANCE;


    double lastEncoderPosition;
    long lastTimeNano;

    double testingVel;

    // Made public so the tuner OpMode can display them in telemetry
    public double curTargetVel = 0;
    public static double F = 11.0;
    public static double P = 70.0;

    Servo Gate;
    public double openPos;
    public double closePos;

    public boolean IsShooting = false;
    public boolean IsOpen = false;

    public Turret(DcMotorEx Flywheel,  boolean isReverse, double  defaultRPM, Servo gate, double openPos, double closePos) {
        this.Flywheel = Flywheel;
        this.defaultRPM = defaultRPM;

        this.Gate = gate;
        this.openPos = openPos;
        this.closePos = closePos;

        Gate.setPosition(closePos);

        if (isReverse){
            Flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        }

        lastEncoderPosition = Flywheel.getCurrentPosition();
        Flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        lastTimeNano = System.nanoTime();

        PIDFCoefficients pidfcoefficients = new PIDFCoefficients(P, 0.0, 0.0, F);
        Flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfcoefficients);
    }


    public Command OpenGate = instant(() -> {Gate.setPosition(openPos); IsOpen = true;});
    public Command CloseGate = instant(() -> {Gate.setPosition(closePos); IsOpen = false;});


    public void updateVel(){
    if (curTargetVel == 0) { //this avoids the motor breaking
        Flywheel.setVelocity(0);
        Flywheel.setPower(0);
    } else {
        Flywheel.setVelocity(curTargetVel);
    }
    }

    public double[] getTelemData() {
        double curVel = Flywheel.getVelocity();
        double error = curTargetVel - curVel;

        return new double[]{curVel, error};
    }

    public double getRPM() {
        long now = System.nanoTime();
        double dt = (now - lastTimeNano) / 1e9;
        if (dt <= 0) return 0;

        double current = Flywheel.getCurrentPosition();
        double delta = current - lastEncoderPosition;

        lastEncoderPosition = current;
        lastTimeNano = now;

        return (delta / encoderResolutionTPR) / dt * 60.0;
    }

    double CurVel;
    double Error;
    double tolerance = 50;

    public Command DoFlywheel = Command.build()
            .setStart(() -> {
                curTargetVel = getShootVel();
                updateVel();
            })
            .setExecute(() -> {
                CurVel = Flywheel.getVelocity();
                Error = curTargetVel - CurVel;
                updateVel();
            })
            .setDone(() -> {
                return Math.abs(Error) <= tolerance;
            })
            .requiring(Flywheel);

    public Command RunFlywheel = Command.build()
            .setStart(() -> {
                curTargetVel = getShootVel();
            })
            .setExecute(() -> {
                updateVel();
            })
            .setDone(() -> false)
            .requiring(Flywheel);



    //slop slop slop
    // RPM requested by the aim system. 0 means "   Idk", so highVel.
    public double aimRPM = 0;

    public void setAimRPM(double rpm) { aimRPM = rpm; }



    public double getShootVel() {
        double rpm = defaultRPM; //(aimRPM > 0) ? aimRPM : defaultRPM;
        rpm = Math.min(rpm, MaxRPM);
        return rpm * encoderResolutionTPR / 60.0;   // RPM -> ticks/s
    }

    public void applyShootVel() { //If dist changes while shooting this corrects
        if (IsShooting) curTargetVel = getShootVel();
    }

    //public Command SpinUp = instant(() -> { curTargetVel = highVel; IsShooting = true; });
    public Command SpinUp = instant(() -> { curTargetVel = getShootVel(); IsShooting = true; });

    public Command StopFlywheel = instant(() -> { curTargetVel = 0; IsShooting = false; });


    public Command WaitForSpeed = Command.build()
            .setExecute(() -> {})
            .setDone(() -> !IsShooting || Math.abs(curTargetVel - Flywheel.getVelocity()) <= tolerance); //finishes when interupted or we are within tolerance

    public Command StartShooting = sequential(SpinUp, WaitForSpeed);
    public Command StopShooting  = parallel(StopFlywheel);




    //Testing scripts
    public void testSpinUp(){
        curTargetVel = testingVel;
    }
    private final Button.ButtonSimple btnDpadUp = new Button.ButtonSimple();
    private final Button.ButtonSimple btnDpadDown = new Button.ButtonSimple();
    private final Button.ButtonSimple btnDpadLeft = new Button.ButtonSimple();
    private final Button.ButtonSimple btnDpadRight = new Button.ButtonSimple();
    private final Button.ButtonSimple btnX = new Button.ButtonSimple();
    private final Button.ButtonSimple btnA = new Button.ButtonSimple();
    private final Button.ButtonSimple btnB = new Button.ButtonSimple();
    private final Button.ButtonSimple btnLeftBumper = new Button.ButtonSimple();
    private final Button.ButtonSimple btnRightBumper = new Button.ButtonSimple();
    public void handleTuningInput(com.qualcomm.robotcore.hardware.Gamepad gamepad) {
        if (btnDpadUp.wasJustPressed(gamepad.dpad_up))          { tuneP(1); updateTune(); }
        if (btnDpadDown.wasJustPressed(gamepad.dpad_down))      { tuneP(-1); updateTune(); }
        if (btnDpadRight.wasJustPressed(gamepad.dpad_right))    { tuneF(1); updateTune(); }
        if (btnDpadLeft.wasJustPressed(gamepad.dpad_left))      { tuneF(-1); updateTune(); }
        if (btnLeftBumper.wasJustPressed(gamepad.left_bumper))  { tuneHigh(1); updateTune(); }
        if (btnRightBumper.wasJustPressed(gamepad.right_bumper)){ tuneHigh(-1); updateTune(); }
        if (btnX.wasJustPressed(gamepad.x))                     { incrementStep(); }
        if (btnA.wasJustPressed(gamepad.a))                     { testSpinUp(); }
//        if (gamepad.b)                                          { kicker.setPower(1);}else{ kicker.setPower(0);}

        updateVel();
    }

    public void incrementStep(){
        stepIndex = (stepIndex + 1) % stepSizes.length;
    }
    public void tuneF(int mult){
        F += stepSizes[stepIndex] * mult;
    }
    public void tuneP(int mult){
        P += stepSizes[stepIndex] * mult;
    }
    public void tuneHigh(int mult){testingVel += stepSizes[stepIndex] * mult;}
    public void updateTune(){
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0.0, 0.0, F);
        Flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
    }

    public double[] stepSizes = {100.0, 10.0, 1.0, 0.1, 0.001, 0.0001};
    public int stepIndex = 1;
    public void sendTelemetry(org.firstinspires.ftc.robotcore.external.Telemetry telemetry) {
        double[] telemData = getTelemData();
        telemetry.addData("Controls", "Dpad Up/Down: P | Dpad Right/Left: F");
        telemetry.addData("Controls", "X: Change Step Size | A: Toggle Target Vel");
        telemetry.addData("Controls", "Bumper Left/Right : Target Vel");
        telemetry.addData("Controls", "B : Run Kicker");
        telemetry.addLine("----------------------------------------");
        telemetry.addData("Current Step Size", stepSizes[stepIndex]);
        telemetry.addData("P Coefficient", P);
        telemetry.addData("F Coefficient", F);
        telemetry.addData("Target Velocity (ticks/s)", curTargetVel);
        telemetry.addData("Actual Velocity (ticks/s)", telemData[0]);
        telemetry.addData("Error (Target - Actual)", telemData[1]);
        telemetry.addData("Calculated RPM", getRPM());
        telemetry.addData("Target Testing Vel", testingVel);
    }
}

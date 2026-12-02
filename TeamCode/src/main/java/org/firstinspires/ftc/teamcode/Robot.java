package org.firstinspires.ftc.teamcode;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.isScheduled;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.revhub.localizers.Encoder;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.subsystems.AimSystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeTransferManager;
import org.firstinspires.ftc.teamcode.subsystems.Turret;

@Configurable
public class Robot {
    Boolean IsRedAlliance;

    // Public as to allow outside reference (67)
    public IntakeTransferManager IntakeManager;
    public Turret PollenTurret;
    public Turret NectarTurret;
    public AimSystem aimSystem;

    public Command ToggleShooting;
    public Command StartShooting;
    public Command StopShooting;
    public Command ToggleSpinUp;

//    public Command ToggleKick;
//    public Command ToggleForceKick;

    public  Command ToggleGate;

    public  double NectarGateSecondPos= 0.3;
    public  double NectarGateFirstPos= 0.1;

    public static  double StartingAngle = 10;
    public HardwareMap hwMap;

    public Command ShootForMoment;
    // Pass HardwareMap into the constructor
    public Robot(HardwareMap hwMap, Boolean IsRedAlliance){
        this.IsRedAlliance = IsRedAlliance;
        this.hwMap = hwMap;

        IntakeManager = new IntakeTransferManager(
                hwMap.get(DcMotor.class, "intake"),
                hwMap.get(DcMotor.class, "transfer"),
                hwMap.get(Servo.class, "flower"));

        PollenTurret = new Turret(hwMap.get(DcMotorEx.class, "PollenTurret"),false, 3400,
                                  hwMap.get(Servo.class, "pollenGate"),  0, 10);

        NectarTurret = new Turret(hwMap.get(DcMotorEx.class, "NectarTurret"), true, 3550,
                                  hwMap.get(Servo.class, "nectarGate"),  0, 10);

        aimSystem = new AimSystem(hwMap.get(CRServo.class, "Swivel"),
                                  hwMap.get(AnalogInput.class, "SwivelTurn"),
                                  hwMap.get(Limelight3A.class, "limelight"), IsRedAlliance);

        aimSystem.setStartAngle(StartingAngle);

        // Robot level commands


        Command spinUpAll = parallel(PollenTurret.SpinUp, NectarTurret.SpinUp);
        Command openAll = parallel(PollenTurret.OpenGate, NectarTurret.OpenGate, IntakeManager.startTransfer);
       Command closeAll = parallel(PollenTurret.CloseGate, NectarTurret.CloseGate, IntakeManager.stopTransfer);


        StartShooting = parallel(PollenTurret.StartShooting, NectarTurret.StartShooting);
        StopShooting  = parallel(PollenTurret.StopShooting,  NectarTurret.StopShooting);
        ToggleShooting = conditional(() -> PollenTurret.IsShooting, StopShooting, StartShooting);

        ShootForMoment = sequential(
                parallel(PollenTurret.SpinUp, NectarTurret.SpinUp),
                race(
                        parallel(PollenTurret.WaitForSpeed, NectarTurret.WaitForSpeed),
                        waitMs((long) 5000)),      // moves on at speed, or after the timeout
//                parallel(kickAll),
                waitMs(5000),                                  // time to feed the balls, tune this
                StopShooting//, stopKickAll
        );


        // B: spin up, or stop flywheel AND kicker
        ToggleSpinUp = conditional(() -> PollenTurret.IsShooting, StopShooting, spinUpAll);

        // X: start a (speed-gated) kick, or stop kicking / cancel a queued kick
        ToggleGate = conditional(
                () -> PollenTurret.IsOpen || PollenTurret.IsOpen,
                closeAll, openAll);

        // Back: failsafe raw kick toggle,
//        ToggleForceKick = conditional(() -> PollenTurret.IsKicking, stopKickAll, forceKickAll);
    }
    public Robot(HardwareMap hwMap) {this(hwMap, true);} //if no boolean passed in assume true

    public void update(){
        aimSystem.update();   // first, so ReqRPM is fresh

        PollenTurret.setAimRPM(aimSystem.ReqRPM);
        NectarTurret.setAimRPM(aimSystem.ReqRPM);

        PollenTurret.applyShootVel();
        NectarTurret.applyShootVel();

        PollenTurret.updateVel();
        NectarTurret.updateVel();
    }
}

package org.firstinspires.ftc.teamcode;
import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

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
    final Boolean IsRedAlliance;

    // Public as to allow outside reference (67)
    public final IntakeTransferManager IntakeManager;
    public final Turret PollenTurret;
    public final Turret NectarTurret;
    public final AimSystem aimSystem;
    public final Servo flower;

    public final Command ToggleShooting;
    public final Command StartShooting;
    public final Command StopShooting;
    public final Command ToggleSpinUp;


    public final Command ToggleGate;

    public final Command ToggleFlower;
    private boolean flowerDown = false;

    private final double upFlowerPos = 0.2133;
    private final double downFlowerPos = 0.5683;

    public static final double StartingAngle = 10;
    public final HardwareMap hwMap;

    public final Command ShootForMoment;
    // Pass HardwareMap into the constructor
    public Robot(HardwareMap hwMap, Boolean IsRedAlliance){
        this.IsRedAlliance = IsRedAlliance;
        this.hwMap = hwMap;

        this.flower = hwMap.get(Servo.class, "flower");
        this.flower.setPosition(upFlowerPos);

        IntakeManager = new IntakeTransferManager(
                hwMap.get(DcMotor.class, "intake"),
                hwMap.get(DcMotor.class, "transfer"),
                hwMap.get(Servo.class, "flower"));

        PollenTurret = new Turret(hwMap.get(DcMotorEx.class, "PollenTurret"),false, 3400,
                                  hwMap.get(Servo.class, "pollenGate"),   0.7961, 0.7056);

        NectarTurret = new Turret(hwMap.get(DcMotorEx.class, "NectarTurret"), false, 3750,
                                  hwMap.get(Servo.class, "nectarGate"),  0.9833, 0.815 );

        aimSystem = new AimSystem(hwMap.get(CRServo.class, "Swivel"),
                                  hwMap.get(AnalogInput.class, "SwivelTurn"),
                                  hwMap.get(Limelight3A.class, "limelight"), IsRedAlliance);

        aimSystem.setStartAngle(StartingAngle);

        // Robot level commands
        ToggleFlower = conditional(()->flowerDown,
                instant(() -> {flower.setPosition(upFlowerPos); flowerDown = false;}),
                instant(() -> {flower.setPosition(downFlowerPos); flowerDown = true;})
        );

        Command spinUpAll = parallel(PollenTurret.SpinUp, NectarTurret.SpinUp);
        Command openAll = parallel(PollenTurret.OpenGate, NectarTurret.OpenGate);//, IntakeManager.startTransfer);
       Command closeAll = parallel(PollenTurret.CloseGate, NectarTurret.CloseGate);//, IntakeManager.stopTransfer);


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
                () -> PollenTurret.IsOpen || NectarTurret.IsOpen,
                closeAll, openAll);

        //innit commands
        closeAll.schedule();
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

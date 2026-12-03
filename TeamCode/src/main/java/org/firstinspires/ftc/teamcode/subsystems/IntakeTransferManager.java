package org.firstinspires.ftc.teamcode.subsystems;

import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

public class IntakeTransferManager {
     DcMotor Intake;
     DcMotor Transfer;
    boolean Collecting = false;
    boolean Expelling = false;

     double HarvesterDownPos = 1;
     double HarvesterUpPos = 0;
    boolean isHarvesterUp= true;

     Servo FlowerHarvester;

    public IntakeTransferManager(DcMotor Intake, DcMotor Transfer, Servo FlowerHarvester) {
        this.Intake = Intake;
        this.Transfer = Transfer;
        this.FlowerHarvester = FlowerHarvester;

        this.FlowerHarvester.setPosition(HarvesterUpPos);

        Intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        Transfer.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public final Command StartCollecting = instant(() -> {Intake.setPower(1); Transfer.setPower(1); Collecting = true; Expelling = false;}).requiring(Intake, Transfer);
    public final Command StopCollecting = instant(() -> {Intake.setPower(0); Transfer.setPower(0); Collecting = false; Expelling = false;}).requiring(Intake, Transfer);
    final Command ReverseIntakeAndTransfer = instant(() -> {Intake.setPower(-1); Transfer.setPower(-1); Collecting = false; Expelling = true;});
    final Command ReverseIntake = instant(() -> {Intake.setPower(-1); Collecting = false; Expelling = true;});

    public final Command LowerHarvester = instant(() -> {FlowerHarvester.setPosition(HarvesterDownPos); isHarvesterUp = false;}).requiring(FlowerHarvester);
    public final Command RaiseHarvester = instant(() -> {FlowerHarvester.setPosition(HarvesterUpPos); isHarvesterUp = true;}).requiring(FlowerHarvester);

    public final Command toggleHarvester = conditional(
            () -> isHarvesterUp,
            LowerHarvester,
            RaiseHarvester
    ).requiring(FlowerHarvester);

    public final Command toggleIntakeMode = conditional(
            () -> Collecting,
            StopCollecting,
            StartCollecting
    ).requiring(Intake, Transfer);

    public final Command toggleReverseIntake = conditional(
            () -> Expelling,
            StopCollecting,
            ReverseIntake
    ).requiring(Intake);

    public final Command toggleReverseIntakeMode = conditional(
            () -> Expelling,
            StopCollecting,
            ReverseIntakeAndTransfer
    ).requiring(Intake, Transfer);
    public final Command startTransfer = instant(() -> Transfer.setPower(1)).requiring(Transfer);
    public final Command stopTransfer = instant(() -> Transfer.setPower(0)).requiring(Transfer);
}
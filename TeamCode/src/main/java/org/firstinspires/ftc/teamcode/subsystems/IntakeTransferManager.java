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

    public Command StartCollecting = instant(() -> {Intake.setPower(1); Transfer.setPower(1); Collecting = true; Expelling = false;}).requiring(Intake, Transfer);
    public Command StopCollecting = instant(() -> {Intake.setPower(0); Transfer.setPower(0); Collecting = false; Expelling = false;}).requiring(Intake, Transfer);
    Command ReveseIntakeAndTransfer = instant(() -> {Intake.setPower(-1); Transfer.setPower(-1); Collecting = false; Expelling = true;});
    Command ReveseIntake = instant(() -> {Intake.setPower(-1); Collecting = false; Expelling = true;});

    public Command LowerHarvester = instant(() -> {FlowerHarvester.setPosition(HarvesterDownPos); isHarvesterUp = false;}).requiring(FlowerHarvester);
    public Command RaiseHarvester = instant(() -> {FlowerHarvester.setPosition(HarvesterUpPos); isHarvesterUp = true;}).requiring(FlowerHarvester);

    public Command toggleHarvester = conditional(
            () -> isHarvesterUp,
            LowerHarvester,
            RaiseHarvester
    ).requiring(FlowerHarvester);

    public Command toggleIntakeMode = conditional(
            () -> Collecting,
            StopCollecting,
            StartCollecting
    ).requiring(Intake, Transfer);

    public Command toggleReverseIntake = conditional(
            () -> Expelling,
            StopCollecting,
            ReveseIntake
    ).requiring(Intake);

    public Command toggleReverseIntakeMode = conditional(
            () -> Expelling,
            StopCollecting,
            ReveseIntakeAndTransfer
    ).requiring(Intake, Transfer);
    public Command startTransfer = instant(() -> {
        Transfer.setPower(1);
    }).requiring(Transfer);
    public Command stopTransfer = instant(() -> {
        Transfer.setPower(0);
    }).requiring(Transfer);
}
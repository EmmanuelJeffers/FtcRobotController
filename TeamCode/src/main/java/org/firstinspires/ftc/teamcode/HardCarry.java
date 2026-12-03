package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorController;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.sql.Time;
import java.util.Timer;

@TeleOp(name = "Carry", group = "N/A")
public class HardCarry extends LinearOpMode {

    private final ElapsedTime runtime = new ElapsedTime();
    private final ElapsedTime delay = new ElapsedTime();

    private DcMotor frontLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor backRightDrive = null;

    private DcMotorEx intakeMotor = null;
    private DcMotorEx shooterMotor = null;
    private Servo gate;

    private final double INTAKE_POWER = 1.0;
    private final double SHOOTER_POWER = -0.69;
    private final double GATE_CLOSE_POS = 0.0;
    private final double GATE_OPEN_POS = 0.25;

    @Override
    public void runOpMode() throws InterruptedException {

        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeft"); // C3
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRight"); // C2
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeft"); // C1
        backRightDrive = hardwareMap.get(DcMotor.class, "backRight"); // C0

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake"); // E0
        shooterMotor = hardwareMap.get(DcMotorEx.class, "shooter"); // E2

        frontLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        backRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);

        gate = hardwareMap.get(Servo.class, "gate");

        telemetry.addData("Status:", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();
        delay.reset();

        while (opModeIsActive()) {

            double max;

            double axial = -gamepad1.left_stick_y;
            double lateral = gamepad1.left_stick_x;
            double yaw = gamepad1.right_stick_x;

            // Combine joystick requests for each axis-motion for determining wheel power

            double frontLeftPower = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower = axial - lateral + yaw;
            double backRightPower = axial + lateral - yaw;

            // Normalize values
            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower /= max;
                frontRightPower /= max;
                backLeftPower /= max;
                backRightPower /= max;
            }

            // Calculate wheel powers
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            // TODO: add button configs
            intakeMotor.setPower(gamepad1.left_trigger);
            shooterMotor.setPower(-gamepad1.right_trigger);

            // Eject
            if (gamepad1.cross) {
                intakeMotor.setPower(-INTAKE_POWER);
            } else {
                intakeMotor.setPower(0.0);
            }

            // gate
            if (gamepad1.dpad_left) {
                gate.setPosition(GATE_CLOSE_POS);
            }
            if (gamepad1.dpad_right) {
                gate.setPosition(GATE_OPEN_POS);
            }

            // Intaking Sequence
            if (gamepad1.left_bumper) {
                gate.setPosition(GATE_CLOSE_POS);
                intakeMotor.setPower(INTAKE_POWER);
            } else {
                intakeMotor.setPower(0);
            }

            // Shooting Sequence
            if (gamepad1.left_bumper) {
                delay.reset();
                gate.setPosition(GATE_OPEN_POS);
                if (delay.seconds() > 1 ) {
                    intakeMotor.setPower(INTAKE_POWER);
                }
            } else {
                intakeMotor.setPower(0);
            }

            telemetry.addData("Status:", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.addData("Intake Power: ", intakeMotor.getPower());
            telemetry.addData("Shooter Power: ", shooterMotor.getPower());
            telemetry.addData("Shooter RPM: ",shooterMotor.getVelocity());

            TelemetryPacket packet = new TelemetryPacket();
            packet.put("Front Left Power", frontLeftPower);
            packet.put("Front Right Power", frontRightPower);
            packet.put("Back Left Power", backLeftPower);
            packet.put("Back Right Power", backRightPower);
            FtcDashboard.getInstance().sendTelemetryPacket(packet);

            telemetry.update();
        }
    }
}

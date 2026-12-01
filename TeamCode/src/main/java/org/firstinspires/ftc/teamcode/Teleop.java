
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;


@TeleOp(name="Teleop", group="Teleop")
public class Teleop extends OpMode
{
    private Hardware hardware;
    private RobotConstants constants;
    private boolean LauncherActive = false;
    private Follower follower;


    @Override
    public void init() {
        hardware = new Hardware(hardwareMap, telemetry);
        constants = new RobotConstants();

        follower = Constants.create(hardwareMap);
        if (hardware.robotPose != null) {
            follower.setPose(hardware.robotPose);
        } else {
            follower.setPose(new Pose(56, 8, Math.toRadians(90)));
        }

        telemetry.addLine(follower.debug().drivetrain().toString());

        telemetry.addLine("Status: Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        follower.update();
        hardware.robotPose = follower.pose();

        hardware.mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        Intake();
        Transfer();
        Launcher();
        //hardware.turret.setTargetPosition(0);
        // WIP
        hardware.targetHive(follower.pose());
        processTeamAndHive();

        hardware.updateTelemetry(follower.pose());
        telemetry.update();
    }

    public void Intake() {
        if (gamepad1.x || (gamepad1.right_bumper && hardware.launcher.getVelocity() > constants.MINIMUM_VELOCITY)) {
            hardware.intake.setPower(1);
        } else if (gamepad1.b) {
            hardware.intake.setPower(-1);
        } else {
            hardware.intake.setPower(0);
        }
    }

    public void Transfer() {
        if (gamepad1.y || (gamepad1.right_bumper && hardware.launcher.getVelocity() > constants.MINIMUM_VELOCITY)) {
            hardware.transfer.setPower(1);
        } else if (gamepad1.b) {
            hardware.transfer.setPower(-1);
        } else {
            hardware.transfer.setPower(0);
        }
    }

    public void Launcher() {
        if (gamepad1.aWasPressed()) {
            LauncherActive = !LauncherActive;
        }
        if (LauncherActive) {
            hardware.launcher.setVelocity(constants.TARGET_VELOCITY);
        } else {
            hardware.launcher.setVelocity(0);
        }
    }
    public void processTeamAndHive() {
        if (gamepad1.guide && gamepad1.xWasPressed()) {
            if (hardware.TEAM == constants.TEAM_BLUE) {
                hardware.TEAM = constants.TEAM_RED;
            } else {
                hardware.TEAM = constants.TEAM_BLUE;
            }
        }
        if (gamepad1.yWasPressed()) {
            if (hardware.HIVE_STATE == constants.HIVE_UP) {
                hardware.HIVE_STATE = constants.HIVE_TIPPED;
            } else {
                hardware.HIVE_STATE = constants.HIVE_UP;
            }
        }
        telemetry.addData("Team: ", hardware.TEAM);
        telemetry.addData("Hive State: ", hardware.HIVE_STATE);
    }
}

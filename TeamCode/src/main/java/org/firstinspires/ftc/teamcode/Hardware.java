/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.bosch.BNO055IMU;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.loop;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

// Ex: "Hardware hardware = new Hardware(hardwareMap, telemetry)"
// https://github.com/SuitBots/ftc_app/blob/isaac5-resq/FtcRobotController/src/main/java/com/suitbots/resq/Isaac5.java
public class Hardware
{
    public DcMotorEx lf, lb, rf, rb, launcher, intake, transfer, turret;

    private final RobotConstants constants = new RobotConstants();

    public int TEAM = constants.TEAM_RED;
    public int HIVE_STATE = constants.HIVE_UP;
    public Pose robotPose = new Pose(56, 8, 90);

    public Telemetry telemetry;
    Hardware(HardwareMap hardwareMap, Telemetry _telemetry) {
        telemetry = _telemetry;


        lf = hardwareMap.get(DcMotorEx.class, "lf");
        lb = hardwareMap.get(DcMotorEx.class, "lb");
        rf = hardwareMap.get(DcMotorEx.class, "rf");
        rb = hardwareMap.get(DcMotorEx.class, "rb");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        turret = hardwareMap.get(DcMotorEx.class, "turret");

        lf.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        lb.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rf.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rb.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        lf.setDirection(constants.lf_direction);
        lb.setDirection(constants.lb_direction);
        rf.setDirection(constants.rf_direction);
        rb.setDirection(constants.rb_direction);
        launcher.setDirection(constants.launcher_direction);
        intake.setDirection(constants.intake_direction);
        transfer.setDirection(constants.transfer_direction);
        turret.setDirection(constants.turret_direction);

        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setTargetPosition(0);
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        turret.setPower(0.3);

    }

    public void mecanumDrive(double forward, double strafe, double rotate) {
        //adjustments for Tarq
        rotate *= 0.75;
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1);
        double LF = (forward + strafe + rotate) / denominator;
        double LB = (forward - strafe + rotate) / denominator;
        double RF = (forward - strafe - rotate) / denominator;
        double RB = (forward + strafe - rotate) / denominator;

        lf.setPower(LF);
        lb.setPower(LB);
        rf.setPower(RF);
        rb.setPower(RB);
    }
    public void aimTurret(double heading) {
        telemetry.addData("Heading (1): ", heading);

        // convert input to [0,360)
        heading = heading - 360*Math.floor(heading/360);

        //clamp function
        heading = Math.max(0, Math.min(270, heading));
        telemetry.addData("Heading (2): ", heading);

        double ticks = heading/360;
        ticks *= 2.5; // gear ratio
        ticks *= 537.6; // ticks to rotation

        turret.setTargetPosition((int)ticks);
        telemetry.addData("Turret Encoder: ", turret.getVelocity());
    }

    public void targetHive(Pose robotPose) {
        if (TEAM == constants.TEAM_RED) {
            if (HIVE_STATE == constants.HIVE_UP) {
                aimTurret(Math.toDegrees((Math.atan2(57 - robotPose.x(), 57 - robotPose.y())) - robotPose.heading()));
            } else {
                aimTurret(Math.atan2(83 - robotPose.x(), 57 - robotPose.y()) - robotPose.heading());
            }
        } else {
            if (HIVE_STATE == constants.HIVE_UP) {
                aimTurret(Math.atan2(57 - robotPose.x(), 84 - robotPose.y()) - robotPose.heading());
            } else {
                aimTurret(Math.atan2(83 - robotPose.x(), 84 - robotPose.y()) - robotPose.heading());
            }
        }


    }

    public void updateShoot() {
        // Basic design for autonomous
        launcher.setVelocity(constants.SHOOT_VELOCITY);
        if (launcher.getVelocity() > constants.SHOOT_VELOCITY * 0.95) {
            intake.setPower(1);
            transfer.setPower(1);
        } else {
            intake.setPower(0);
            transfer.setPower(0);
        }

    }

    public void updateTelemetry(Pose pose) {
        telemetry.addData("LF: ",lf.getVelocity());
        telemetry.addData("LB: ",lb.getVelocity());
        telemetry.addData("RF: ",rf.getVelocity());
        telemetry.addData("RB: ",rb.getVelocity());
        telemetry.addData("Launcher", launcher.getVelocity());

        telemetry.addData("Robot X", pose.x());
        telemetry.addData("Robot Y", pose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(pose.heading()));

    }

    public Command startFlywheel = instant(() -> launcher.setVelocity(constants.SHOOT_VELOCITY));
    public Command stopFlywheel = instant(() -> launcher.setVelocity(0));
    public Command shoot = sequential(
            loop(sequential(
                    waitUntil(() -> launcher.getVelocity() > constants.SHOOT_VELOCITY * 0.98),
                    instant(() -> intake.setPower(1)),
                    instant(() -> transfer.setPower(1)),
                    waitUntil(() -> launcher.getVelocity() < constants.SHOOT_VELOCITY * 0.98),
                    instant(() -> intake.setPower(0)),
                    instant(() -> transfer.setPower(0))

            )).raceWith(waitMs(3000)),
            instant(() -> intake.setPower(0)),
            instant(() -> transfer.setPower(0))
    );
/*
waitUntil(() -> launcher.getVelocity() > constants.SHOOT_VELOCITY * 0.98).raceWith(waitMs(5000)),
            instant(() -> intake.setPower(1)),
            instant(() -> transfer.setPower(1)),
            waitMs(2000), // shooting time
            instant(() -> intake.setPower(0)),
            instant(() -> transfer.setPower(0))
*/

}

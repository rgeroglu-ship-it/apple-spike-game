public class Player extends GameObject {
    private double yVelocity = 0;
    private boolean canJump = false;

    public Player() {
        super("assets/Player(22x26x11).png", 22, 26);
    }

    @Override
    public void update() {
        animate(11, 5);
    }

    public double getYVelocity() {
        return yVelocity;
    }

    public void setYVelocity(double yVelocity) {
        this.yVelocity = yVelocity;
    }

    public boolean isCanJump() {
        return canJump;
    }

    public void setCanJump(boolean canJump) {
        this.canJump = canJump;
    }
}
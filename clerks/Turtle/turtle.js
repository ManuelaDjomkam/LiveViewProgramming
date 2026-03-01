class Turtle {
    constructor(canvas) {
        this.canvas = canvas;
        this.ctx = canvas.getContext('2d');
        this.reset();
    }

    reset() {
        this.ctx.reset();
        this.x = this.canvas.width / 2;
        this.y = this.canvas.height / 2;
        this.angle = 0;
        this.penDown();
        this.color("black");
    }

    penDown() {
        this.isPenDown = true;
    }

    penUp() {
        this.isPenDown = false;
    }

    forward(distance) {
        const radians = (this.angle * Math.PI) / 180;
        const newX = this.x + distance * Math.cos(radians);
        const newY = this.y + distance * Math.sin(radians);

        if (this.isPenDown) {
            this.ctx.beginPath();
            this.ctx.moveTo(this.x, this.y);
            this.ctx.lineTo(newX, newY);
            this.ctx.stroke();
        }

        this.x = newX;
        this.y = newY;
    }

    backward(distance) {
        this.forward(-distance);
    }

    right(degrees) {
        this.angle += degrees;
    }

    left(degrees) {
        this.angle -= degrees;
    }

    color(color) {
        this.ctx.strokeStyle = color;
    }

    lineWidth(width) {
        this.ctx.lineWidth = width;
    }

    text(text, font = '15px sans-serif', align = 'center') {
        const radians = (this.angle * Math.PI) / 180 + Math.PI / 2.0;
        this.ctx.save();
        this.ctx.translate(this.x, this.y);
        this.ctx.rotate(radians);
        this.ctx.font = font;
        this.ctx.fillStyle = this.ctx.strokeStyle;
        this.ctx.textAlign = align;
        this.ctx.fillText(text, 0, 0);
        this.ctx.restore();
    }

    write(char){
        this.ctx.fillText(char, this.x, this.y); 
    }

    zoom(factor) {
        this.ctx.scale(factor, factor);
    }

    pan(x, y) {
        this.ctx.translate(x, y);
    }

    fillCircle(radius) {
        this.ctx.beginPath();
        this.ctx.fillStyle = this.ctx.strokeStyle;
        this.ctx.arc(this.x, this.y, radius, 0, 2 * Math.PI);
        this.ctx.fill();
    }

    resetTransform() {
        this.ctx.setTransform(1, 0, 0, 1, 0, 0);
    }
}
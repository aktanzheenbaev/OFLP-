const canvas = document.getElementById("game");
const ctx = canvas.getContext("2d");

canvas.width = innerWidth;
canvas.height = innerHeight;

const fruits = ["🍎","🍊","🍉","🍇","🍓","🍌"];
const eatSound = new Audio("https://actions.google.com/sounds/v1/cartoon/pop.ogg");

let snake = [], bots = [], food = [];
let score = 0, state="menu";
let mouse={x:0,y:0};
let playerHue = 0;

document.addEventListener("mousemove", e=>{
    mouse.x=e.clientX;
    mouse.y=e.clientY;
});

function startGame(){
    state="play";
    document.getElementById("menu").style.display="none";

    snake=[{x:300,y:300}];
    bots=[];
    food=[];
    score=0;
    playerHue=0;

    document.getElementById("score").innerText="Очки: 0";

    for(let i=0;i<6;i++) bots.push(createBot());
    spawnFood(120);
}

function gameOver(){
    state="menu";
    document.getElementById("menu").style.display="block";
    document.getElementById("menu").innerHTML=`
        <h1>💀 Game Over</h1>
        <p>Очки: ${score}</p>
        <button onclick="startGame()">RESTART</button>
    `;
}

function createBot(){
    let body=[];
    let x=Math.random()*canvas.width;
    let y=Math.random()*canvas.height;

    for(let i=0;i<8;i++){
        body.push({x:x-i*5,y:y});
    }

    return {body, hue:Math.random()*360};
}

function spawnFood(n){
    for(let i=0;i<n;i++){
        food.push({
            x:Math.random()*canvas.width,
            y:Math.random()*canvas.height,
            fruit:fruits[Math.floor(Math.random()*fruits.length)]
        });
    }
}

function explode(body){
    for(let p of body){
        food.push({
            x:p.x,
            y:p.y,
            fruit:fruits[Math.floor(Math.random()*fruits.length)]
        });
    }
}

function moveSnake(){
    let head=snake[0];

    let dx=mouse.x-canvas.width/2;
    let dy=mouse.y-canvas.height/2;
    let dist=Math.hypot(dx,dy)||1;

    let vx=dx/dist*3;
    let vy=dy/dist*3;

    let newHead={x:head.x+vx,y:head.y+vy};
    snake.unshift(newHead);

    let ate=false;
    for(let i=food.length-1;i>=0;i--){
        if(Math.hypot(food[i].x-newHead.x,food[i].y-newHead.y)<10){
            eatSound.currentTime=0;
            eatSound.play();
            food.splice(i,1);
            score++;
            document.getElementById("score").innerText="Очки: "+score;
            ate=true;
            break;
        }
    }

    if(!ate) snake.pop();
}

function moveBots(){
    for(let bot of bots){
        bot.hue+=2;

        let head=bot.body[0];
        let target;
        let min=Infinity;

        let targets=[...food, snake[0]];
        for(let o of bots) if(o!==bot) targets.push(o.body[0]);

        for(let t of targets){
            let d=Math.hypot(t.x-head.x,t.y-head.y);
            if(d<min){min=d; target=t;}
        }

        if(!target) continue;

        let dx=target.x-head.x;
        let dy=target.y-head.y;
        let dist=Math.hypot(dx,dy)||1;

        let vx=dx/dist*2;
        let vy=dy/dist*2;

        let newHead={x:head.x+vx,y:head.y+vy};
        bot.body.unshift(newHead);

        let ate=false;
        for(let i=food.length-1;i>=0;i--){
            if(Math.hypot(food[i].x-newHead.x,food[i].y-newHead.y)<10){
                food.splice(i,1);
                ate=true;
                break;
            }
        }

        if(!ate) bot.body.pop();
    }
}

function checkCollisions(){
    let head=snake[0];

    for(let bot of bots){
        for(let part of bot.body){
            if(Math.hypot(part.x-head.x,part.y-head.y)<8){
                explode(snake);
                gameOver();
                return;
            }
        }
    }

    for(let bot of bots){
        let h=bot.body[0];
        for(let part of snake){
            if(Math.hypot(part.x-h.x,part.y-h.y)<8){
                explode(bot.body);
                bot.body=createBot().body;
            }
        }
    }
}

function update(){
    if(state!=="play") return;

    playerHue+=2;

    moveSnake();
    moveBots();
    checkCollisions();

    if(food.length<100) spawnFood(20);

    let maxBots=6+Math.floor(score/10);

    if(bots.length<maxBots){
        if(Math.random()<0.02){
            bots.push(createBot());
        }
    }

    if(bots.length>20) bots.shift();
}

function draw(){
    ctx.fillStyle="#000";
    ctx.fillRect(0,0,canvas.width,canvas.height);

    if(state!=="play") return;

    let head=snake[0];
    let offsetX=canvas.width/2-head.x;
    let offsetY=canvas.height/2-head.y;

    ctx.font="20px Arial";

    for(let f of food){
        ctx.fillText(f.fruit,f.x+offsetX,f.y+offsetY);
    }

    for(let bot of bots){
        for(let i=0;i<bot.body.length;i++){
            let s=bot.body[i];
            ctx.fillStyle=`hsl(${bot.hue+i*5},100%,50%)`;
            ctx.beginPath();
            ctx.arc(s.x+offsetX,s.y+offsetY,5,0,Math.PI*2);
            ctx.fill();
        }
    }

    for(let i=0;i<snake.length;i++){
        let s=snake[i];
        ctx.fillStyle=`hsl(${playerHue+i*5},100%,50%)`;
        ctx.beginPath();
        ctx.arc(s.x+offsetX,s.y+offsetY,6,0,Math.PI*2);
        ctx.fill();
    }
}

function loop(){
    update();
    draw();
    requestAnimationFrame(loop);
}

loop();
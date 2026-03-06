import * as d3 from "https://cdn.jsdelivr.net/npm/d3@7/+esm";


const STEP_COMPARISON = 0;
const STEP_INTERCHANGE = 1;

export const appState = {
  currentStepIndex: 0,
  isPlaying: false,
  speed: 1,
  currentRecorder: null,
  runs: [],
  array: [],
  sortedIndices: new Set(),
  allResults: {} 
};


export function initializeVisualizer() {
  appState.currentRecorder = null;
  
  appState.array = [];
  appState.currentStepIndex = 0;
  appState.isPlaying = false;
  appState.sortedIndices.clear();

  createVisualization();
}


export function initializeVisualizerFromResult(algoName, result) {
  const sampleRun = result.sampleRun;
  
  
  if (sampleRun.steps) {
    sampleRun.steps.forEach(step => {
      step.type = Number(step.type);
      step.idx1 = Number(step.idx1);
      step.idx2 = Number(step.idx2);
    });
  }
  
  appState.currentRecorder = sampleRun;

  if (sampleRun.initialArray) {
    appState.array = sampleRun.initialArray.map((value, id) => ({ value, id }));
    appState.originalArray = [...sampleRun.initialArray];
  } else {
    console.warn("Initial array not provided by backend!");
  }

  appState.currentStepIndex = 0;
  appState.isPlaying = false;
  appState.sortedIndices.clear();

  createVisualization();
}


export function createVisualization() {
  const container = document.getElementById("visualizer");
  const width = container.clientWidth;
  const height = container.clientHeight;

  
  d3.select("#visualizer").selectAll("svg").remove();

  const margin = { top: 40, right: 40, bottom: 40, left: 40 };
  const innerWidth = width - margin.left - margin.right;
  const innerHeight = height - margin.top - margin.bottom;

  
  const svg = d3
    .select("#visualizer")
    .append("svg")
    .attr("width", width)
    .attr("height", height);

  const g = svg
    .append("g")
    .attr("transform", `translate(${margin.left},${margin.top})`);

  
  const maxValue = d3.max(appState.array, d => d.value);
  const xScale = d3
    .scaleBand()
    .domain(d3.range(appState.array.length))
    .range([0, innerWidth])
    .padding(0.1);

  const yScale = d3
    .scaleLinear()
    .domain([0, maxValue])
    .range([innerHeight, 0]);

  
  const bars = g
    .selectAll(".bar")
    .data(appState.array, d => d.id)
    .enter()
    .append("rect")
    .attr("class", "bar default")
    .attr("x", (d, i) => xScale(i))
    .attr("y", (d) => yScale(d.value))
    .attr("width", xScale.bandwidth())
    .attr("height", (d) => innerHeight - yScale(d.value))
    .attr("data-index", (d, i) => i);

  
  if (appState.array.length <= 50) {
    g.selectAll(".bar-label")
      .data(appState.array, d => d.id)
      .enter()
      .append("text")
      .attr("class", "bar-label")
      .attr("x", (d, i) => xScale(i) + xScale.bandwidth() / 2)
      .attr("y", (d) => yScale(d.value) - 5)
      .attr("text-anchor", "middle")
      .attr("dy", "0")
      .text((d) => d.value)
      .attr("font-size", "12px")
      .attr("font-weight", "600")
      .attr("fill", "#6b7280");
  }

  
  appState.svg = svg;
  appState.g = g;
  appState.xScale = xScale;
  appState.yScale = yScale;
  appState.innerHeight = innerHeight;
  appState.margin = margin;
  appState.width = width;
  appState.height = height;
}


export function playAnimation() {
  if (appState.isPlaying || !appState.currentRecorder) return;

  appState.isPlaying = true;
  document.getElementById("play-btn").disabled = true;
  document.getElementById("pause-btn").disabled = false;

  const animateStep = () => {
    if (!appState.isPlaying || appState.currentStepIndex >= appState.currentRecorder.steps.length) {
      appState.isPlaying = false;
      document.getElementById("play-btn").disabled = false;
      document.getElementById("pause-btn").disabled = true;
      console.log("[DEBUG] Animation ended. isPlaying:", appState.isPlaying, "stepIndex:", appState.currentStepIndex, "totalSteps:", appState.currentRecorder.steps.length);
      return;
    }

    const step = appState.currentRecorder.steps[appState.currentStepIndex];

    
    if (appState.currentStepIndex < 3) {
      console.log("[DEBUG] Step", appState.currentStepIndex, ":", JSON.stringify(step), "| type===COMP:", step.type === STEP_COMPARISON, "| type===SWAP:", step.type === STEP_INTERCHANGE);
    }

    
    if (step.type === STEP_INTERCHANGE) {
      [appState.array[step.idx1], appState.array[step.idx2]] = [
        appState.array[step.idx2],
        appState.array[step.idx1]
      ];
    }

    
    if (appState.currentStepIndex === appState.currentRecorder.steps.length - 1) {
      
      for (let i = 0; i < appState.array.length; i++) {
        appState.sortedIndices.add(i);
      }
    }

    updateBars(step);
    appState.currentStepIndex++;

    
    const delay = 400 / appState.speed;
    setTimeout(animateStep, delay);
  };

  animateStep();
}

export function pauseAnimation() {
  appState.isPlaying = false;
  document.getElementById("play-btn").disabled = false;
  document.getElementById("pause-btn").disabled = true;
}

export function resetAnimation() {
  if (!appState.currentRecorder) return;

  appState.isPlaying = false;
  appState.currentStepIndex = 0;

  const arrayToUse = appState.originalArray || [];
  appState.array = arrayToUse.map((value, id) => ({ value, id }));
  appState.sortedIndices.clear();

  const playBtn = document.getElementById("play-btn");
  const pauseBtn = document.getElementById("pause-btn");
  if (playBtn) playBtn.disabled = false;
  if (pauseBtn) pauseBtn.disabled = true;

  createVisualization();
}


function updateBars(step) {
  const bars = appState.g.selectAll(".bar")
    .data(appState.array, d => d.id);
  const labels = appState.g.selectAll(".bar-label")
    .data(appState.array, d => d.id);

  
  const duration = 100 / appState.speed;

  
  bars.each(function (d, i) {
    const bar = d3.select(this);
    if (appState.sortedIndices.has(i)) {
      bar.attr("class", "bar sorted");
    } else {
      bar.attr("class", "bar default");
    }
  });

  
  if (step.type === STEP_COMPARISON) {
    bars.filter((d, i) => i === step.idx1 || i === step.idx2)
      .attr("class", "bar comparing");
  } else if (step.type === STEP_INTERCHANGE) {
    bars.filter((d, i) => i === step.idx1 || i === step.idx2)
      .attr("class", "bar interchanging");
  }

  
  bars
    .transition()
    .duration(duration)
    .attr("x", (d, i) => appState.xScale(i))
    .attr("y", (d) => appState.yScale(d.value))
    .attr("height", (d) => appState.innerHeight - appState.yScale(d.value));

  if (appState.array.length <= 80) {
    labels
      .transition()
      .duration(duration)
      .attr("x", (d, i) => appState.xScale(i) + appState.xScale.bandwidth() / 2)
      .attr("y", (d) => appState.yScale(d.value) - 5)
      .text((d) => d.value);
  }
}



export function updateSpeedValue(speed) {
  appState.speed = speed;
  
  const precision = speed >= 10 ? 0 : (speed >= 1 ? 1 : 2);
  document.getElementById("speed-value").textContent = speed.toFixed(precision) + "x";
}
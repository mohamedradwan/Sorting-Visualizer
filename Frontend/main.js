
import {
  appState,
  initializeVisualizer,
  initializeVisualizerFromResult,
  createVisualization,
  playAnimation,
  pauseAnimation,
  resetAnimation,
  updateSpeedValue
} from './visualizer.js';


function init() {
 
  initializeVisualizer();

 

  
  document.getElementById("play-btn").addEventListener("click", () => {
    playAnimation();
  });

 
  document.getElementById("pause-btn").addEventListener("click", () => {
    pauseAnimation();
  });

 
  document.getElementById("reset-btn").addEventListener("click", () => {
    resetAnimation();
  });

 
  document.getElementById("speed-slider").addEventListener("input", (e) => {
    updateSpeedValue(parseFloat(e.target.value));
  });

 
  const inputModeRadios = document.querySelectorAll('input[name="input-mode"]');
  const generatedOptions = document.getElementById("generated-options");
  const csvOptions = document.getElementById("csv-options");

  inputModeRadios.forEach(radio => {
    radio.addEventListener("change", (e) => {
      if (e.target.value === "generated") {
        generatedOptions.style.display = "flex";
        csvOptions.style.display = "none";
      } else {
        generatedOptions.style.display = "none";
        csvOptions.style.display = "flex";
      }
    });
  });

 
  document.getElementById("run-btn").addEventListener("click", async () => {
    const inputMode = document.querySelector('input[name="input-mode"]:checked').value;
    const runs = parseInt(document.getElementById("num-runs").value);
    const selectedAlgos = Array.from(document.querySelectorAll('input[name="algorithm"]:checked'))
      .map(cb => cb.value);

    if (selectedAlgos.length === 0) {
      alert("Please select at least one algorithm!");
      return;
    }

    let payload = {
      algorithms: selectedAlgos,
      runs: runs,
      inputType: inputMode
    };

    if (inputMode === "generated") {
      payload.size = parseInt(document.getElementById("array-size").value);
      payload.pattern = document.getElementById("array-pattern").value;
    } else {
      const fileInput = document.getElementById("csv-file");
      if (fileInput.files.length === 0) {
        alert("Please upload a CSV file!");
        return;
      }

      try {
        const file = fileInput.files[0];
        const text = await file.text();
        const customArray = parseCSV(text);
        console.log("Parsed CSV array:", customArray);

        if (customArray.length === 0) {
          alert("Invalid or empty CSV file!");
          return;
        }

        payload.customArray = customArray;
        payload.size = customArray.length; 
        console.log("Payload being sent:", payload);
      } catch (error) {
        console.error("Error reading CSV:", error);
        alert("Failed to read CSV file.");
        return;
      }
    }

    
    const runBtn = document.getElementById("run-btn");
    const originalText = runBtn.textContent;
    runBtn.disabled = true;
    runBtn.classList.add("loading");
    runBtn.innerHTML = '<span class="spinner"></span> Processing...';

    try {
      const response = await fetch("http://localhost:8080/sort", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });

      if (!response.ok) throw new Error("Backend request failed");

      const data = await response.json();
      console.log("Backend response:", data);

     
      appState.allResults = data.results;
      updateUIForResults(data);

    } catch (error) {
      console.error("Error running visualization:", error);
      alert("Failed to connect to backend server. Make sure it is running on port 8080.");
    } finally {
     
      runBtn.disabled = false;
      runBtn.classList.remove("loading");
      runBtn.innerHTML = originalText;
    }
  });

  function parseCSV(text) {
    return text.split(/[,\n\r]+/)
      .map(val => val.trim())
      .filter(val => val !== "")
      .map(val => parseInt(val))
      .filter(val => !isNaN(val));
  }

  function updateUIForResults(data) {
    const results = data.results;
    const algoSelector = document.getElementById("algo-selector");
    algoSelector.innerHTML = '<option value="">Select algorithm to visualize...</option>';

    
    const metricsBody = document.getElementById("metrics-body");
    metricsBody.innerHTML = "";

    Object.keys(results).forEach(algoName => {
     
      const option = document.createElement("option");
      option.value = algoName;
      option.textContent = algoName.charAt(0).toUpperCase() + algoName.slice(1);
      algoSelector.appendChild(option);

    
      const res = results[algoName];
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${algoName.charAt(0).toUpperCase() + algoName.slice(1)}</td>
        <td>${document.getElementById("num-runs").value}</td>
        <td>${data.size}</td>
        <td>${data.mode}</td>
        <td>${res.avgRuntime.toFixed(2)}ms</td>
        <td>${res.avgComparisons.toFixed(0)}</td>
        <td>${res.avgInterchanges.toFixed(0)}</td>
      `;
      metricsBody.appendChild(row);
    });

    
    const firstAlgo = Object.keys(results)[0];
    if (firstAlgo) {
      algoSelector.value = firstAlgo;
      const event = new Event('change');
      algoSelector.dispatchEvent(event);
    }
  }

  
  document.getElementById("algo-selector").addEventListener("change", (e) => {
    const selectedAlgo = e.target.value;
    if (selectedAlgo && appState.allResults[selectedAlgo]) {
      const result = appState.allResults[selectedAlgo];
      
      initializeVisualizerFromResult(selectedAlgo, result);
    }
  });

  
  window.addEventListener("resize", () => {
    if (appState.currentRecorder && !appState.isPlaying) {
      createVisualization();
    }
  });

  console.log("Sorting Visualizer initialized");
}

if (document.readyState === "loading") {
  window.addEventListener("DOMContentLoaded", init);
} else {
  init();
}
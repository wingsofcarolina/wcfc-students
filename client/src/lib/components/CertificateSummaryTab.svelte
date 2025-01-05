<div class=chart>
        <canvas id='myChart'></canvas>
</div>

<script>
    import { onMount } from 'svelte';
    import { notifier } from '@beyonk/svelte-notifications'
    import Chart from 'chart.js/auto';

    let myChart = $state(null);
    // let soloHours = $state(null); // [0,0,14,22,19,18,0,0];

    onMount(async () => {
        loadSoloHours();
        drawChart();
    });

    async function loadSoloHours() {
        const response = await fetch('/api/stat/certificateHours', {
            withCredentials: true
        });
        if (response.ok) {
            let result = await response.json();
            myChart.data.datasets[0].data = result;
            myChart.data.datasets[0].label = 'Certificate Hours';
            myChart.update();
        } else {
            notifier.danger('No solo data returned!');
        }
	}


    function drawChart () {
        const ctx = document.getElementById('myChart');
        console.log('ctx : ', ctx);

        var dataLabels = ["40-49", "50-59", "60-69", "70-79", "80-89", "90-99", "100-119", "120+"];
        const data = {
            labels: dataLabels,
            datasets: [{
                data: [],
                backgroundColor: [
                'rgba(255, 99, 132, 0.2)',
                'rgba(255, 159, 64, 0.2)',
                'rgba(255, 205, 86, 0.2)',
                'rgba(75, 192, 192, 0.2)',
                'rgba(54, 162, 235, 0.2)',
                'rgba(153, 102, 255, 0.2)',
                'rgba(201, 203, 207, 0.2)',
                'rgba(255, 205, 86, 0.2)'
                ],
                borderColor: [
                'rgb(255, 99, 132)',
                'rgb(255, 159, 64)',
                'rgb(255, 205, 86)',
                'rgb(75, 192, 192)',
                'rgb(54, 162, 235)',
                'rgb(153, 102, 255)',
                'rgb(201, 203, 207)',
                'rgb(255, 205, 86)'
                ],
                borderWidth: 1
            }]
        };                

        const config = {
            type: 'bar',
            data: data,
            options: {
                plugins: {
                    legend: {
                        display: true,
                        labels: {
                            boxWidth: 0,
                            font: {
                                size: 16,
                                weight: 600
                            }
                        }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true
                    }
                }
            },
        };

        myChart = new Chart(ctx, config);
    }
    
    // function drawChart () {
    //     const ctx = document.getElementById('myChart');
    //     console.log('ctx : ', ctx);

    //     var soloHours = [0,0,14,22,19,18,0,0];
    //     var dataLabels = ["0-9", "10-19", "20-29", "30-39", "40-49", "50-59", "60-69", "70+"];
    //     var myChart = new Chart(ctx, {
    //         type: 'bar',
    //         data: {
    //             labels: dataLabels,
    //             datasets: [{
    //                 label: 'Student Solo Hours',
    //                 data: soloHours,
    //                 backgroundColor: 'rgba(255, 99, 132, 1)',
    //             }]
    //         },
    //         options: {
    //             scales: {
    //                 x: [{
    //                     display: false,
    //                     barPercentage: 1.3
    //                 }, {
    //                     display: true
    //                 }],
    //                 y: [{
    //                     ticks: {
    //                     beginAtZero:true
    //                     }
    //                 }]
    //             }
    //         }
    //     });
    // }
</script>

<style>
    .chart {
        width: 200;
        height: 200;
    }
</style>

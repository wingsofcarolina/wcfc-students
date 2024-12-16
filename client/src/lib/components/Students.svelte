<script>

    let { students, memberId = $bindable() } = $props();
</script>

<table>
    <tbody>
        <tr><th colspan=2></th><th>Start</th><th colspan=2>Solo</th><th colspan=2>Checkride</th></tr>
        <tr>
            <th>Name</th><th>Member</th>
            <th>Date</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th>
            <th></th>
        </tr>
        {#each students as student}
            <tr class="type">
                <td class="label">{student.lastName}, {student.firstName}</td>
                <td>{student.memberNumber}</td>
                {#if student.startDate == null}
                    <td>------</td>
                    <td>------</td>
                {:else}
                    <td>{new Date(student.startDate).toLocaleDateString("en-US")}</td>
                {/if}
                {#if student.soloDate == null}
                    <td>------</td>
                    <td>------</td>
                {:else}
                    <td>{new Date(student.soloDate).toLocaleDateString("en-US")}</td>
                    <td>{student.soloHours.toFixed(1)}</td>
                {/if}
                {#if student.certificateDate == null}
                    <td>------</td>
                    <td>------</td>
                {:else}
                    <td>{new Date(student.certificateDate).toLocaleDateString("en-US")}</td>
                    <td>{student.certificateHours.toFixed(1)}</td>
                {/if}
                <td><button onclick={() => {memberId = student.memberNumber}}>Edit</button></td>
            </tr>
        {/each}
    </tbody>
</table>

<style>
    table, th {
        border: 1px solid;
        border-collapse: collapse;
        width: 100%;
    }
    td {
        text-align: center;
        padding: 5px;
        border: 1px solid;
    }
    .label {
        text-align: left;
        font-weight: bold;
    }
</style>
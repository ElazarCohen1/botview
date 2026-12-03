<script lang="ts">
    import type {ReviewFile, ReviewLine} from "../../types/Review";
    import CommentBox from "./CommentBox.svelte";

    let {file}: { file: ReviewFile } = $props();

    interface Row {
        type: "ADDED" | "DELETED";
        number: number | null;
        content: string;
    }

    // Une ligne MODIFIED donne deux lignes à l'écran : l'ancienne puis la nouvelle
    function toRows(line: ReviewLine): Row[] {
        const before: Row = {type: "DELETED", number: line.lineNumber, content: line.oldValue ?? ""};
        const after: Row = {type: "ADDED", number: line.lineNumber, content: line.newValue ?? ""};

        if (line.status === "ADDED") return [after];
        if (line.status === "DELETED") return [before];
        // l'ancien numéro d'une ligne modifiée n'est pas stocké
        return [{...before, number: null}, after];
    }

    // Vrai si des lignes non stockées séparent celle-ci de la précédente
    const hasGap = (index: number): boolean =>
        index > 0 && file.lines[index].lineNumber > file.lines[index - 1].lineNumber + 1;
</script>

<div class="card">
    <div class="card-header font-monospace small text-break">{file.path}</div>

    <div class="overflow-auto">
        <table class="font-monospace small w-100">
            <tbody>
            {#each file.lines as line, index (line.id)}
                {#if hasGap(index)}
                    <tr class="gap">
                        <td class="number">⋯</td>
                        <td colspan="2"></td>
                    </tr>
                {/if}
                {#each toRows(line) as row (row.type)}
                    <tr class:added={row.type === "ADDED"} class:deleted={row.type === "DELETED"}>
                        <td class="number">{row.number}</td>
                        <td class="sign">{row.type === "ADDED" ? "+" : "-"}</td>
                        <td class="code">{row.content}</td>
                    </tr>
                {/each}
                <tr>
                    <td colspan="3">
                        {#each line.comments as comment (comment.id)}
                            <CommentBox {comment}/>
                        {/each}
                    </td>
                </tr>
            {/each}
            </tbody>
        </table>
    </div>
</div>

<style>
    .number {
        width: 3.5rem;
        padding: 0 0.5rem;
        text-align: right;
        user-select: none;
        opacity: 0.5;
    }

    .sign {
        width: 1.5rem;
        text-align: center;
        user-select: none;
    }

    .code {
        white-space: pre;
        padding-right: 1rem;
    }

    .added { background: rgba(var(--bs-success-rgb), 0.18); }
    .deleted { background: rgba(var(--bs-danger-rgb), 0.18); }
    .gap { background: rgba(var(--bs-primary-rgb), 0.15); }
</style>
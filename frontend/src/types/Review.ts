// Mêmes valeurs que les ENUM review_status et analysis_status de DatabaseInitializer
export type ReviewStatus = "PENDING" | "RUNNING" | "DONE" | "FAILED";
export type AnalysisStatus = ReviewStatus;

export interface Analysis {
    id: number;
    tool: string;
    status: AnalysisStatus;
    result: string | null;
}

export interface Review {
    id: number;
    globalComment: string | null;
    status: ReviewStatus;
    isBlocking: boolean;
    createdAt: string;
    analyses: Analysis[];
    pullRequestId: number;
    repositoryId:number
}


export type ChangeStatus = "ADDED" | "MODIFIED" | "DELETED" | "RENAMED";

// COMMENTS_ON
export interface LineComment {
    id: number;
    message: string;
    humanFlag: boolean;
}

// MODIFIED_LINE
export interface ReviewLine {
    id: number;
    lineNumber: number;
    status: ChangeStatus;
    oldValue?: string | null;
    newValue?: string | null;
    comments: LineComment[];
}

export interface ReviewFile {
    id: number;
    path: string;
    status: ChangeStatus;
    lines: ReviewLine[];
}

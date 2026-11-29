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


export type FileStatus = "ADDED" | "MODIFIED" | "DELETED" | "RENAMED";

export interface LineComment {
    id: number;
    line: number;
    side: "OLD" | "NEW";
    comment: string;
}

export interface ReviewFile {
    id: number;
    path: string;
    status: FileStatus;
    patch: string | null;
    comments: LineComment[];
}
